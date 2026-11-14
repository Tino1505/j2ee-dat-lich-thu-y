package com.cuncung.controller.customer;

import com.cuncung.entity.Cart;
import com.cuncung.exception.BusinessException;
import com.cuncung.security.CurrentUser;
import com.cuncung.service.CartService;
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
 * Controller phục vụ Giỏ hàng của Khách hàng (/cart).
 */
@Controller
@RequestMapping("/cart")
@RequiredArgsConstructor
public class CartController {

    private final CurrentUser currentUser;
    private final CartService cartService;

    @GetMapping
    public String viewCart(Model model) {
        Long userId = currentUser.requireUserId();
        Cart cart = cartService.getOrCreateCart(userId);
        model.addAttribute("cart", cart);
        model.addAttribute("subtotal", cartService.calculateSubtotal(cart));
        return "customer/cart";
    }

    @PostMapping("/add")
    public String addToCart(
            @RequestParam Long productId,
            @RequestParam(defaultValue = "1") int quantity,
            RedirectAttributes redirectAttributes) {
        try {
            cartService.addToCart(currentUser.requireUserId(), productId, quantity);
            redirectAttributes.addFlashAttribute("successMessage", "Đã thêm sản phẩm vào giỏ hàng!");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/cart";
    }

    @PostMapping("/items/{id}/update")
    public String updateQuantity(
            @PathVariable Long id,
            @RequestParam int quantity,
            RedirectAttributes redirectAttributes) {
        try {
            cartService.updateItemQuantity(currentUser.requireUserId(), id, quantity);
            redirectAttributes.addFlashAttribute("successMessage", "Đã cập nhật số lượng trong giỏ hàng.");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/cart";
    }

    @PostMapping("/items/{id}/remove")
    public String removeItem(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            cartService.removeItem(currentUser.requireUserId(), id);
            redirectAttributes.addFlashAttribute("successMessage", "Đã xóa sản phẩm khỏi giỏ hàng.");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/cart";
    }
}

