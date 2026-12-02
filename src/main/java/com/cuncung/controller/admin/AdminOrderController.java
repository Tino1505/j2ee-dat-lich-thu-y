package com.cuncung.controller.admin;

import com.cuncung.entity.Order;
import com.cuncung.entity.User;
import com.cuncung.entity.enums.FulfillmentMethod;
import com.cuncung.entity.enums.OrderStatus;
import com.cuncung.exception.BusinessException;
import com.cuncung.repository.OrderRepository;
import com.cuncung.repository.OrderRepository.AdminOrderKpiProjection;
import com.cuncung.security.CurrentUser;
import com.cuncung.service.OrderService;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controller quản lý Đơn hàng (/admin/orders):
 * Hỗ trợ xử lý cả 2 luồng đơn Giao hàng tận nơi (DELIVERY) và Hẹn đến cửa hàng nhận (IN_STORE).
 * Sử dụng Two-Step DB Pagination (phân trang ID + batch fetch EntityGraph) & DB-level KPI aggregation.
 */
@Controller
@RequestMapping("/admin/orders")
@RequiredArgsConstructor
public class AdminOrderController {

    private static final int PAGE_SIZE = 20;
    private static final Sort DEFAULT_SORT = Sort.by(Sort.Direction.DESC, "createdAt")
            .and(Sort.by(Sort.Direction.DESC, "id"));

    private final OrderRepository orderRepository;
    private final OrderService orderService;
    private final CurrentUser currentUser;
    private final Clock clock;

    @GetMapping
    public String listOrders(
            @RequestParam(name = "keyword", required = false) String keyword,
            @RequestParam(name = "status", required = false) String statusFilter,
            @RequestParam(name = "method", required = false) FulfillmentMethod methodFilter,
            @RequestParam(name = "dateRange", defaultValue = "TODAY") String dateRange,
            @RequestParam(name = "fromDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(name = "toDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
            @RequestParam(name = "page", defaultValue = "0") int page,
            Model model) {

        LocalDate today = LocalDate.now(clock);
        String normalizedRange = (dateRange == null || dateRange.isBlank()) ? "TODAY" : dateRange.trim().toUpperCase(Locale.ROOT);
        LocalDate effectiveFrom = fromDate;
        LocalDate effectiveTo = toDate;

        switch (normalizedRange) {
            case "TODAY" -> {
                effectiveFrom = today;
                effectiveTo = today;
            }
            case "THIS_WEEK" -> {
                effectiveFrom = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
                effectiveTo = effectiveFrom.plusDays(6);
            }
            case "LAST_WEEK" -> {
                LocalDate startOfThisWeek = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
                effectiveFrom = startOfThisWeek.minusWeeks(1);
                effectiveTo = startOfThisWeek.minusDays(1);
            }
            case "THIS_MONTH" -> {
                effectiveFrom = today.withDayOfMonth(1);
                effectiveTo = today.with(TemporalAdjusters.lastDayOfMonth());
            }
            case "LAST_MONTH" -> {
                LocalDate prevMonth = today.minusMonths(1);
                effectiveFrom = prevMonth.withDayOfMonth(1);
                effectiveTo = prevMonth.with(TemporalAdjusters.lastDayOfMonth());
            }
            case "ALL" -> {
                effectiveFrom = null;
                effectiveTo = null;
            }
            case "CUSTOM" -> {
                if (effectiveFrom != null && effectiveTo != null && effectiveFrom.isAfter(effectiveTo)) {
                    LocalDate tmp = effectiveFrom;
                    effectiveFrom = effectiveTo;
                    effectiveTo = tmp;
                }
            }
            default -> {
                normalizedRange = "TODAY";
                effectiveFrom = today;
                effectiveTo = today;
            }
        }

        String trimmedKeyword = keyword != null ? keyword.trim() : "";
        String queryKeyword = trimmedKeyword.isEmpty() ? null : trimmedKeyword;

        // Hỗ trợ tìm kiếm trực tiếp theo mã ngắn (D-3597 / P-0001) ngay tại tầng SQL
        FulfillmentMethod shortCodeMethod = null;
        String shortCodeSuffix = null;
        if (queryKeyword != null && queryKeyword.length() > 2) {
            String upper = queryKeyword.toUpperCase(Locale.ROOT);
            if (upper.startsWith("D-")) {
                shortCodeMethod = FulfillmentMethod.DELIVERY;
                shortCodeSuffix = queryKeyword.substring(2).trim();
            } else if (upper.startsWith("P-")) {
                shortCodeMethod = FulfillmentMethod.IN_STORE;
                shortCodeSuffix = queryKeyword.substring(2).trim();
            }
            if (shortCodeSuffix != null && shortCodeSuffix.isEmpty()) {
                shortCodeSuffix = null;
                shortCodeMethod = null;
            }
        }

        // Chuẩn hóa bộ lọc trạng thái (gộp DELIVERED & COMPLETED thành RECEIVED)
        String normalizedStatus = (statusFilter == null || statusFilter.isBlank())
                ? ""
                : statusFilter.trim().toUpperCase(Locale.ROOT);
        if ("DELIVERED".equals(normalizedStatus) || "COMPLETED".equals(normalizedStatus)) {
            normalizedStatus = "RECEIVED";
        }
        if (methodFilter == FulfillmentMethod.IN_STORE && "SHIPPING".equals(normalizedStatus)) {
            normalizedStatus = "";
        }

        boolean filterByStatus = !normalizedStatus.isEmpty();
        List<OrderStatus> targetStatuses = resolveTargetStatuses(normalizedStatus);

        LocalDateTime fromDateTime = effectiveFrom != null ? effectiveFrom.atStartOfDay() : null;
        LocalDateTime toDateTime = effectiveTo != null ? effectiveTo.plusDays(1).atStartOfDay() : null;

        // Bước 1: Phân trang theo ID trực tiếp ở SQL Server (OFFSET/FETCH + countQuery tường minh)
        int safePage = Math.max(0, page);
        Page<Long> idPage = orderRepository.findAdminOrderIds(
                fromDateTime, toDateTime, methodFilter,
                filterByStatus, targetStatuses,
                queryKeyword, shortCodeMethod, shortCodeSuffix,
                PageRequest.of(safePage, PAGE_SIZE, DEFAULT_SORT));
        if (idPage.getTotalPages() > 0 && safePage >= idPage.getTotalPages()) {
            idPage = orderRepository.findAdminOrderIds(
                    fromDateTime, toDateTime, methodFilter,
                    filterByStatus, targetStatuses,
                    queryKeyword, shortCodeMethod, shortCodeSuffix,
                    PageRequest.of(idPage.getTotalPages() - 1, PAGE_SIZE, DEFAULT_SORT));
        }

        // Bước 2: Batch-fetch chi tiết cho đúng các đơn thuộc trang hiện tại (tránh N+1 & HHH90003004)
        List<Order> pageContent;
        if (idPage.isEmpty()) {
            pageContent = List.of();
        } else {
            Map<Long, Order> orderMap = orderRepository.findWithDetailsByIdIn(idPage.getContent()).stream()
                    .collect(Collectors.toMap(Order::getId, Function.identity()));
            pageContent = idPage.getContent().stream()
                    .map(orderMap::get)
                    .filter(Objects::nonNull)
                    .toList();
        }
        Page<Order> orderPage = new PageImpl<>(pageContent, idPage.getPageable(), idPage.getTotalElements());

        // Bước 3: Tổng hợp 4 thẻ KPI trực tiếp tại tầng Database
        AdminOrderKpiProjection kpi = orderRepository.summarizeAdminOrderKpis(
                fromDateTime, toDateTime, methodFilter,
                filterByStatus, targetStatuses,
                queryKeyword, shortCodeMethod, shortCodeSuffix);
        long totalOrdersCount = kpi != null ? kpi.getTotalCount() : 0L;
        long inStoreOrdersCount = kpi != null && kpi.getInStoreCount() != null ? kpi.getInStoreCount() : 0L;
        long deliveryOrdersCount = kpi != null && kpi.getDeliveryCount() != null ? kpi.getDeliveryCount() : 0L;
        BigDecimal totalRevenue = kpi != null && kpi.getTotalRevenue() != null ? kpi.getTotalRevenue() : BigDecimal.ZERO;

        // Map mã đơn rút gọn: D-3597 (Giao hàng) / P-0001 (Hẹn nhận)
        Map<Long, String> shortCodes = new HashMap<>();
        for (Order ord : pageContent) {
            shortCodes.put(ord.getId(), formatShortCode(ord));
        }

        // Danh sách tùy chọn trạng thái (chỉ 1 lựa chọn "Đã nhận", ẩn "Đang giao" khi lọc Hẹn nhận)
        Map<String, String> statusOptions = new LinkedHashMap<>();
        statusOptions.put("PENDING", "Chờ xác nhận");
        statusOptions.put("CONFIRMED", "Đã xác nhận");
        if (methodFilter != FulfillmentMethod.IN_STORE) {
            statusOptions.put("SHIPPING", "Đang giao");
        }
        statusOptions.put("RECEIVED", "Đã nhận");
        statusOptions.put("CANCELLED", "Đã hủy");

        model.addAttribute("orders", pageContent);
        model.addAttribute("orderPage", orderPage);
        model.addAttribute("shortCodes", shortCodes);
        model.addAttribute("totalOrdersCount", totalOrdersCount);
        model.addAttribute("inStoreOrdersCount", inStoreOrdersCount);
        model.addAttribute("deliveryOrdersCount", deliveryOrdersCount);
        model.addAttribute("totalRevenue", totalRevenue);
        model.addAttribute("statusOptions", statusOptions);
        model.addAttribute("methods", FulfillmentMethod.values());
        model.addAttribute("keyword", trimmedKeyword);
        model.addAttribute("selectedStatus", normalizedStatus);
        model.addAttribute("selectedMethod", methodFilter);
        model.addAttribute("selectedDateRange", normalizedRange);
        model.addAttribute("fromDate", effectiveFrom);
        model.addAttribute("toDate", effectiveTo);
        return "admin/orders";
    }

    @PostMapping("/{id}/status")
    public String updateOrderStatus(
            @PathVariable Long id,
            @RequestParam("status") OrderStatus targetStatus,
            @RequestParam(name = "cancelReason", required = false) String cancelReason,
            RedirectAttributes redirectAttributes) {

        User adminUser = currentUser.requireUser();
        try {
            Order updated = orderService.updateStatusByAdmin(id, targetStatus, adminUser, cancelReason);
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Đã cập nhật đơn hàng " + formatShortCode(updated) + " sang trạng thái '" + updated.getStatus().getDisplayName() + "'.");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/orders";
    }

    private List<OrderStatus> resolveTargetStatuses(String normalizedStatus) {
        if (normalizedStatus == null || normalizedStatus.isEmpty()) {
            // Danh sách không rỗng để tránh lỗi cú pháp IN () trong JPQL khi filterByStatus = false
            return List.of(OrderStatus.PENDING);
        }
        if ("RECEIVED".equals(normalizedStatus)) {
            return List.of(OrderStatus.DELIVERED, OrderStatus.COMPLETED);
        }
        try {
            return List.of(OrderStatus.valueOf(normalizedStatus));
        } catch (IllegalArgumentException ex) {
            return List.of(OrderStatus.PENDING);
        }
    }

    private String formatShortCode(Order order) {
        String prefix = order.getFulfillmentMethod() == FulfillmentMethod.DELIVERY ? "D-" : "P-";
        String code = order.getCode();
        if (code != null && !code.isBlank()) {
            int lastDash = code.lastIndexOf('-');
            if (lastDash >= 0 && lastDash < code.length() - 1) {
                return prefix + code.substring(lastDash + 1);
            }
            return prefix + code;
        }
        return prefix + String.format("%04d", order.getId() != null ? order.getId() : 0L);
    }
}
