package com.cuncung.commerce.presentation.admin;

import com.cuncung.commerce.domain.DiscountType;
import com.cuncung.commerce.infrastructure.persistence.PromotionRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/promotions")
@RequiredArgsConstructor
public class AdminPromotionController {

  private final PromotionRepository promotionRepository;
  private final com.cuncung.commerce.application.PromotionManagementService management;

  @GetMapping
  public String listPromotions(Model model) {
    model.addAttribute("promotions", promotionRepository.findAll());
    model.addAttribute("discountTypes", DiscountType.values());
    return "admin/promotions";
  }

  @PostMapping
  public String createPromotion(
      @RequestParam("code") String code,
      @RequestParam("name") String name,
      @RequestParam("discountType") DiscountType discountType,
      @RequestParam("discountValue") BigDecimal discountValue,
      @RequestParam(name = "maxDiscountAmount", required = false) BigDecimal maxDiscountAmount,
      @RequestParam(name = "minOrderAmount", defaultValue = "0") BigDecimal minOrderAmount,
      @RequestParam("startAt") @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
          LocalDateTime startAt,
      @RequestParam("endAt") @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm") LocalDateTime endAt,
      @RequestParam(name = "usageLimit", required = false) Integer usageLimit,
      @RequestParam(name = "perUserLimit", defaultValue = "1") Integer perUserLimit,
      @RequestParam(name = "description", required = false) String description,
      RedirectAttributes redirectAttributes) {
    try {
      management.create(
          code,
          name,
          discountType,
          discountValue,
          maxDiscountAmount,
          minOrderAmount,
          startAt,
          endAt,
          usageLimit,
          perUserLimit,
          description);
      redirectAttributes.addFlashAttribute("successMessage", "Đã tạo khuyến mãi.");
    } catch (com.cuncung.platform.error.BusinessException ex) {
      redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
    }
    return "redirect:/admin/promotions";
  }

  @PostMapping("/{id}/toggle-active")
  public String togglePromotionActive(
      @PathVariable Long id, RedirectAttributes redirectAttributes) {
    management.toggle(id);
    redirectAttributes.addFlashAttribute("successMessage", "Đã cập nhật khuyến mãi.");
    return "redirect:/admin/promotions";
  }
}
