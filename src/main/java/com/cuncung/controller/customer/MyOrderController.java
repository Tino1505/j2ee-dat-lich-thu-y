package com.cuncung.controller.customer;

import com.cuncung.entity.Order;
import com.cuncung.exception.AccessDeniedBusinessException;
import com.cuncung.exception.BusinessException;
import com.cuncung.exception.ResourceNotFoundException;
import com.cuncung.repository.OrderRepository;
import com.cuncung.security.CurrentUser;
import com.cuncung.service.OrderService;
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
 * Controller xem lịch sử Đơn mua hàng và Hủy đơn của Khách hàng (/customer/orders).
 */
@Controller
@RequestMapping("/customer/orders")
@RequiredArgsConstructor
public class MyOrderController {

    private final CurrentUser currentUser;
    private final OrderRepository orderRepository;
    private final OrderService orderService;

    @GetMapping
    public String myOrders(Model model) {
        Long userId = currentUser.requireUserId();
        model.addAttribute("orders", orderRepository.findByCustomer_IdOrderByCreatedAtDesc(userId));
        return "customer/orders";
    }

    @GetMapping("/{id}")
    public String orderDetail(@PathVariable Long id, Model model) {
        Long userId = currentUser.requireUserId();
        Order order = orderRepository.findWithDetailsById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn hàng."));

        if (!order.getCustomer().getId().equals(userId)) {
            throw new AccessDeniedBusinessException("Bạn không có quyền xem đơn hàng này.");
        }

        model.addAttribute("order", order);
        return "customer/order-detail";
    }

    @PostMapping("/{id}/cancel")
    public String cancelOrder(
            @PathVariable Long id,
            @RequestParam(required = false) String cancelReason,
            RedirectAttributes redirectAttributes) {
        try {
            orderService.cancelOrderByCustomer(id, currentUser.requireUserId(), cancelReason);
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Đã hủy đơn hàng và hoàn trả số lượng tồn kho thành công.");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/customer/orders/" + id;
    }
}

