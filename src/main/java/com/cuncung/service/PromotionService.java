package com.cuncung.service;

import com.cuncung.entity.Promotion;
import com.cuncung.entity.enums.DiscountType;
import com.cuncung.exception.BusinessException;
import com.cuncung.repository.PromotionRepository;
import com.cuncung.repository.PromotionUsageRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Dịch vụ kiểm tra điều kiện và tính số tiền giảm giá của mã khuyến mãi (BR-PRO-01 -> BR-PRO-06).
 */
@Service
@RequiredArgsConstructor
public class PromotionService {

    private final PromotionRepository promotionRepository;
    private final PromotionUsageRepository promotionUsageRepository;
    private final Clock clock;

    public record AppliedPromotion(Promotion promotion, BigDecimal discountAmount) {}

    @Transactional(readOnly = true)
    public AppliedPromotion validateAndCalculate(String rawCode, Long userId, BigDecimal subtotal) {
        String code = rawCode == null ? "" : rawCode.trim().toUpperCase();
        if (code.isEmpty()) {
            return new AppliedPromotion(null, BigDecimal.ZERO);
        }

        Promotion promo = promotionRepository.findByCodeIgnoreCase(code)
                .orElseThrow(() -> new BusinessException("Mã khuyến mãi '" + code + "' không tồn tại."));

        if (!promo.isActive()) {
            throw new BusinessException("Mã khuyến mãi '" + code + "' hiện đang tạm ngưng.");
        }

        LocalDateTime now = LocalDateTime.now(clock);
        if (now.isBefore(promo.getStartAt()) || now.isAfter(promo.getEndAt())) {
            throw new BusinessException("Mã khuyến mãi '" + code + "' chưa bắt đầu hoặc đã hết hạn sử dụng.");
        }

        if (promo.getUsageLimit() != null && promo.getUsedCount() >= promo.getUsageLimit()) {
            throw new BusinessException("Mã khuyến mãi '" + code + "' đã hết tổng lượt sử dụng.");
        }

        if (subtotal.compareTo(promo.getMinOrderAmount()) < 0) {
            throw new BusinessException(
                    "Đơn hàng chưa đạt giá trị tối thiểu ("
                            + promo.getMinOrderAmount().toPlainString()
                            + " đ) để áp dụng mã '" + code + "'.");
        }

        long usedByUser = promotionUsageRepository.countByPromotion_IdAndUser_Id(promo.getId(), userId);
        if (usedByUser >= promo.getPerUserLimit()) {
            throw new BusinessException(
                    "Bạn đã sử dụng hết số lượt cho phép (" + promo.getPerUserLimit() + " lần) của mã '" + code + "'.");
        }

        BigDecimal discount;
        if (promo.getDiscountType() == DiscountType.PERCENT) {
            discount = subtotal.multiply(promo.getDiscountValue())
                    .divide(new BigDecimal("100"), 0, RoundingMode.HALF_UP);
            if (promo.getMaxDiscountAmount() != null && discount.compareTo(promo.getMaxDiscountAmount()) > 0) {
                discount = promo.getMaxDiscountAmount();
            }
        } else {
            discount = promo.getDiscountValue();
        }

        if (discount.compareTo(subtotal) > 0) {
            discount = subtotal;
        }

        return new AppliedPromotion(promo, discount);
    }
}

