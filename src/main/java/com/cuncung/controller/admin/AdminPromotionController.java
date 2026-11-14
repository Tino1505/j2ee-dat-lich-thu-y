package com.cuncung.controller.admin;

import com.cuncung.entity.Promotion;
import com.cuncung.entity.enums.DiscountType;
import com.cuncung.exception.ResourceNotFoundException;
import com.cuncung.repository.PromotionRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controller quản lý Mã khuyến mãi & Voucher (/admin/promotions).
 */
@Controller
@RequestMapping("/admin/promotions")
@RequiredArgsConstructor
public class AdminPromotionController {

    private final PromotionRepository promotionRepository;

    @GetMapping
    public String listPromotions(Model model) {
        model.addAttribute("promotions", promotionRepository.findAll());
        model.addAttribute("discountTypes", DiscountType.values());
        return "admin/promotions";
    }

    @PostMapping
    @Transactional
    public String createPromotion(
            @RequestParam("code") String code,
            @RequestParam("name") String name,
            @RequestParam("discountType") DiscountType discountType,
            @RequestParam("discountValue") BigDecimal discountValue,
            @RequestParam(name = "maxDiscountAmount", required = false) BigDecimal maxDiscountAmount,
            @RequestParam(name = "minOrderAmount", defaultValue = "0") BigDecimal minOrderAmount,
            @RequestParam("startAt") @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm") LocalDateTime startAt,
            @RequestParam("endAt") @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm") LocalDateTime endAt,
            @RequestParam(name = "usageLimit", required = false) Integer usageLimit,
            @RequestParam(name = "perUserLimit", defaultValue = "1") Integer perUserLimit,
            @RequestParam(name = "description", required = false) String description,
            RedirectAttributes redirectAttributes) {

        String normalizedCode = code.trim().toUpperCase();
        if (promotionRepository.existsByCodeIgnoreCase(normalizedCode)) {
            redirectAttributes.addFlashAttribute("errorMessage", "Mã khuyến mãi '" + normalizedCode + "' đã tồn tại.");
            return "redirect:/admin/promotions";
        }

        if (!endAt.isAfter(startAt)) {
            redirectAttributes.addFlashAttribute("errorMessage", "Thời gian kết thúc phải sau thời gian bắt đầu.");
            return "redirect:/admin/promotions";
        }

        Promotion promotion = new Promotion();
        promotion.setCode(normalizedCode);
        promotion.setName(name.trim());
        promotion.setDescription(description != null && !description.isBlank() ? description.trim() : null);
        promotion.setDiscountType(discountType);
        promotion.setDiscountValue(discountValue);
        promotion.setMaxDiscountAmount(maxDiscountAmount);
        promotion.setMinOrderAmount(minOrderAmount != null ? minOrderAmount : BigDecimal.ZERO);
        promotion.setStartAt(startAt);
        promotion.setEndAt(endAt);
        promotion.setUsageLimit(usageLimit);
        promotion.setUsedCount(0);
        promotion.setPerUserLimit(Math.max(1, perUserLimit));
        promotion.setActive(true);

        promotionRepository.save(promotion);
        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Đã tạo chương trình khuyến mãi '" + promotion.getCode() + "' thành công.");
        return "redirect:/admin/promotions";
    }

    @PostMapping("/{id}/toggle-active")
    @Transactional
    public String togglePromotionActive(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        Promotion promotion = promotionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy chương trình khuyến mãi."));
        promotion.setActive(!promotion.isActive());
        promotionRepository.save(promotion);
        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Đã cập nhật trạng thái khuyến mãi '" + promotion.getCode() + "'.");
        return "redirect:/admin/promotions";
    }
}

