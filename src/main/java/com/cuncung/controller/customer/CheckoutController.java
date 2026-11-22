package com.cuncung.controller.customer;

import com.cuncung.config.AppProperties;
import com.cuncung.dto.request.CheckoutRequest;
import com.cuncung.entity.Cart;
import com.cuncung.entity.CustomerProfile;
import com.cuncung.entity.Order;
import com.cuncung.entity.User;
import com.cuncung.entity.enums.FulfillmentMethod;
import com.cuncung.exception.BusinessException;
import com.cuncung.repository.CustomerProfileRepository;
import com.cuncung.repository.PromotionRepository;
import com.cuncung.security.CurrentUser;
import com.cuncung.service.CartService;
import com.cuncung.service.OrderService;
import jakarta.validation.Valid;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controller phục vụ trang Đặt hàng & Thanh toán (/checkout).
 */
@Controller
@RequestMapping("/checkout")
@RequiredArgsConstructor
public class CheckoutController {

    private final CurrentUser currentUser;
    private final CartService cartService;
    private final OrderService orderService;
    private final CustomerProfileRepository customerProfileRepository;
    private final PromotionRepository promotionRepository;
    private final AppProperties appProperties;
    private final Clock clock;

    @GetMapping
    public String checkoutPage(Model model, RedirectAttributes redirectAttributes) {
        User user = currentUser.requireUser();
        Cart cart = cartService.getOrCreateCart(user.getId());
        if (cart.getItems() == null || cart.getItems().isEmpty()) {
            redirectAttributes.addFlashAttribute("warningMessage", "Giỏ hàng của bạn đang trống, vui lòng chọn sản phẩm trước.");
            return "redirect:/cart";
        }

        List<LocalDateTime> pickupSlots = orderService.generateAvailablePickupSlots();
        if (!model.containsAttribute("checkoutRequest")) {
            CustomerProfile profile = customerProfileRepository.findByUser_Id(user.getId())
                    .orElseGet(CustomerProfile::new);
            CheckoutRequest form = new CheckoutRequest();
            form.setReceiverName(user.getFullName() != null ? user.getFullName() : "");
            form.setReceiverPhone(user.getPhone() != null ? user.getPhone() : "");
            form.setShippingAddress(profile.getAddress());
            form.setFulfillmentMethod(FulfillmentMethod.DELIVERY);
            if (!pickupSlots.isEmpty()) {
                form.setPickupAt(pickupSlots.getFirst());
            }
            model.addAttribute("checkoutRequest", form);
        }

        populateCheckoutModel(model, user, cart, pickupSlots);
        return "customer/checkout";
    }

    @PostMapping
    public String submitCheckout(
            @Valid @ModelAttribute("checkoutRequest") CheckoutRequest checkoutRequest,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        User user = currentUser.requireUser();
        Cart cart = cartService.getOrCreateCart(user.getId());
        List<LocalDateTime> pickupSlots = orderService.generateAvailablePickupSlots();

        if (bindingResult.hasErrors()) {
            populateCheckoutModel(model, user, cart, pickupSlots);
            return "customer/checkout";
        }

        try {
            Order order = orderService.placeOrder(user.getId(), checkoutRequest);
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Đặt hàng thành công! Mã đơn hàng của bạn là " + order.getCode() + ".");
            return "redirect:/customer/orders/" + order.getId();
        } catch (BusinessException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            populateCheckoutModel(model, user, cart, pickupSlots);
            return "customer/checkout";
        }
    }

    private void populateCheckoutModel(Model model, User user, Cart cart, List<LocalDateTime> pickupSlots) {
        model.addAttribute("user", user);
        model.addAttribute("cart", cart);
        model.addAttribute("subtotal", cartService.calculateSubtotal(cart));
        model.addAttribute("flatShippingFee", appProperties.getShipping().getFlatFee());
        model.addAttribute("pickupSlots", pickupSlots);
        model.addAttribute("activePromotions", promotionRepository.findActivePromotions(LocalDateTime.now(clock)));
    }
}

