package com.cuncung.controller.admin;

import com.cuncung.entity.Order;
import com.cuncung.entity.User;
import com.cuncung.entity.enums.FulfillmentMethod;
import com.cuncung.entity.enums.OrderStatus;
import com.cuncung.exception.BusinessException;
import com.cuncung.repository.OrderRepository;
import com.cuncung.security.CurrentUser;
import com.cuncung.service.OrderService;
import java.util.List;
import lombok.RequiredArgsConstructor;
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
 */
@Controller
@RequestMapping("/admin/orders")
@RequiredArgsConstructor
public class AdminOrderController {

    private final OrderRepository orderRepository;
    private final OrderService orderService;
    private final CurrentUser currentUser;

    @GetMapping
    public String listOrders(
            @RequestParam(name = "status", required = false) OrderStatus statusFilter,
            @RequestParam(name = "method", required = false) FulfillmentMethod methodFilter,
            Model model) {

        List<Order> allOrders = orderRepository.findAllByOrderByCreatedAtDesc();

        long totalOrdersCount = allOrders.size();
        long inStoreOrdersCount = allOrders.stream()
                .filter(o -> o.getFulfillmentMethod() == FulfillmentMethod.IN_STORE)
                .count();
        long deliveryOrdersCount = allOrders.stream()
                .filter(o -> o.getFulfillmentMethod() == FulfillmentMethod.DELIVERY)
                .count();
        long pendingOrdersCount = allOrders.stream()
                .filter(o -> o.getStatus() == OrderStatus.PENDING)
                .count();

        List<Order> orders = allOrders.stream()
                .filter(o -> statusFilter == null || o.getStatus() == statusFilter)
                .filter(o -> methodFilter == null || o.getFulfillmentMethod() == methodFilter)
                .toList();

        model.addAttribute("orders", orders);
        model.addAttribute("totalOrdersCount", totalOrdersCount);
        model.addAttribute("inStoreOrdersCount", inStoreOrdersCount);
        model.addAttribute("deliveryOrdersCount", deliveryOrdersCount);
        model.addAttribute("pendingOrdersCount", pendingOrdersCount);
        model.addAttribute("statuses", OrderStatus.values());
        model.addAttribute("methods", FulfillmentMethod.values());
        model.addAttribute("selectedStatus", statusFilter);
        model.addAttribute("selectedMethod", methodFilter);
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
                    "Đã cập nhật đơn hàng " + updated.getCode() + " sang trạng thái '" + updated.getStatus().getDisplayName() + "'.");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/orders";
    }
}

