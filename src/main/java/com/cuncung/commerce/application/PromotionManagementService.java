package com.cuncung.commerce.application;

import com.cuncung.commerce.domain.DiscountType;
import com.cuncung.commerce.domain.Promotion;
import com.cuncung.commerce.infrastructure.persistence.PromotionRepository;
import com.cuncung.platform.application.AuditService;
import com.cuncung.platform.error.BusinessException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PromotionManagementService {
  private final PromotionRepository promotionRepository;
  private final AuditService audit;

  @Transactional
  public void create(
      String code,
      String name,
      DiscountType discountType,
      BigDecimal discountValue,
      BigDecimal maxDiscountAmount,
      BigDecimal minOrderAmount,
      LocalDateTime startAt,
      LocalDateTime endAt,
      Integer usageLimit,
      Integer perUserLimit,
      String description) {
    if (code == null
        || !code.matches("[A-Za-z0-9_-]{1,30}")
        || name == null
        || name.isBlank()
        || discountValue == null
        || discountValue.signum() <= 0
        || perUserLimit == null
        || perUserLimit < 1
        || minOrderAmount == null
        || minOrderAmount.signum() < 0
        || !endAt.isAfter(startAt)
        || usageLimit != null && usageLimit < 1
        || maxDiscountAmount != null && maxDiscountAmount.signum() <= 0)
      throw new BusinessException("Thông tin khuyến mãi không hợp lệ.");
    if (discountType == DiscountType.PERCENT && discountValue.compareTo(new BigDecimal("100")) > 0)
      throw new BusinessException("Tỷ lệ giảm giá không vượt quá 100%.");
    String normalizedCode = code.toUpperCase(java.util.Locale.ROOT);
    if (promotionRepository.existsByCodeIgnoreCase(normalizedCode))
      throw new BusinessException("Mã khuyến mãi đã tồn tại.");
    Promotion promotion = new Promotion();
    promotion.setCode(normalizedCode);
    promotion.setName(name.trim());
    promotion.setDescription(
        description != null && !description.isBlank() ? description.trim() : null);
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
    audit.record("PROMOTION_CREATED", "Promotion", promotion.getId(), normalizedCode);
  }

  @Transactional
  public void toggle(Long id) {
    var promotion = promotionRepository.findById(id).orElseThrow();
    promotion.setActive(!promotion.isActive());
    audit.record("PROMOTION_STATUS_CHANGED", "Promotion", id, null);
  }
}
