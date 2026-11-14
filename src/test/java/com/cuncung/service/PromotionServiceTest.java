package com.cuncung.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import com.cuncung.entity.Promotion;
import com.cuncung.entity.enums.DiscountType;
import com.cuncung.exception.BusinessException;
import com.cuncung.repository.PromotionRepository;
import com.cuncung.repository.PromotionUsageRepository;
import com.cuncung.service.PromotionService.AppliedPromotion;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PromotionServiceTest {

    @Mock
    private PromotionRepository promotionRepository;

    @Mock
    private PromotionUsageRepository promotionUsageRepository;

    private Clock fixedClock;
    private PromotionService promotionService;

    @BeforeEach
    void setUp() {
        fixedClock = Clock.fixed(Instant.parse("2026-11-14T03:00:00Z"), ZoneId.of("Asia/Ho_Chi_Minh"));
        promotionService = new PromotionService(promotionRepository, promotionUsageRepository, fixedClock);
    }

    @Test
    @DisplayName("Mã trống trả về giảm giá 0 đ và không gắn promotion")
    void blankCodeReturnsZeroDiscount() {
        AppliedPromotion result = promotionService.validateAndCalculate("   ", 4L, new BigDecimal("500000"));
        assertThat(result.promotion()).isNull();
        assertThat(result.discountAmount()).isEqualByComparingTo("0");
    }

    @Test
    @DisplayName("Mã PERCENT tính đúng phần trăm và áp dụng trần giảm tối đa (maxDiscountAmount)")
    void percentCodeAppliesCapCorrectly() {
        Promotion promo = buildPromo("WELCOME10", DiscountType.PERCENT, "10", "100000", "200000");
        when(promotionRepository.findByCodeIgnoreCase("WELCOME10")).thenReturn(Optional.of(promo));
        when(promotionUsageRepository.countByPromotion_IdAndUser_Id(1L, 4L)).thenReturn(0L);

        AppliedPromotion result = promotionService.validateAndCalculate("welcome10", 4L, new BigDecimal("2500000"));
        assertThat(result.promotion()).isSameAs(promo);
        assertThat(result.discountAmount()).isEqualByComparingTo("100000");
    }

    @Test
    @DisplayName("Mã FIXED giảm đúng số tiền cố định khi đủ đơn tối thiểu")
    void fixedCodeAppliesExactDiscount() {
        Promotion promo = buildPromo("FREESHIP30", DiscountType.FIXED, "30000", null, "300000");
        when(promotionRepository.findByCodeIgnoreCase("FREESHIP30")).thenReturn(Optional.of(promo));
        when(promotionUsageRepository.countByPromotion_IdAndUser_Id(1L, 4L)).thenReturn(0L);

        AppliedPromotion result = promotionService.validateAndCalculate("FREESHIP30", 4L, new BigDecimal("400000"));
        assertThat(result.discountAmount()).isEqualByComparingTo("30000");
    }

    @Test
    @DisplayName("Ném BusinessException khi đơn hàng chưa đạt giá trị tối thiểu (BR-PRO-03)")
    void throwsWhenSubtotalBelowMinimum() {
        Promotion promo = buildPromo("PETLOVE100", DiscountType.FIXED, "100000", null, "1000000");
        when(promotionRepository.findByCodeIgnoreCase("PETLOVE100")).thenReturn(Optional.of(promo));

        assertThatThrownBy(() -> promotionService.validateAndCalculate("PETLOVE100", 4L, new BigDecimal("600000")))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("tối thiểu");
    }

    @Test
    @DisplayName("Ném BusinessException khi khách hàng đã dùng hết số lượt cho phép (perUserLimit)")
    void throwsWhenPerUserLimitReached() {
        Promotion promo = buildPromo("WELCOME10", DiscountType.PERCENT, "10", "100000", "200000");
        when(promotionRepository.findByCodeIgnoreCase("WELCOME10")).thenReturn(Optional.of(promo));
        when(promotionUsageRepository.countByPromotion_IdAndUser_Id(1L, 4L)).thenReturn(1L);

        assertThatThrownBy(() -> promotionService.validateAndCalculate("WELCOME10", 4L, new BigDecimal("500000")))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("hết số lượt");
    }

    @Test
    @DisplayName("Ném BusinessException khi mã khuyến mãi đã hết hạn")
    void throwsWhenPromotionExpired() {
        Promotion promo = buildPromo("EXPIRED", DiscountType.FIXED, "50000", null, "0");
        promo.setEndAt(LocalDateTime.now(fixedClock).minusDays(1));
        when(promotionRepository.findByCodeIgnoreCase("EXPIRED")).thenReturn(Optional.of(promo));

        assertThatThrownBy(() -> promotionService.validateAndCalculate("EXPIRED", 4L, new BigDecimal("500000")))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("hết hạn");
    }

    private Promotion buildPromo(
            String code,
            DiscountType type,
            String value,
            String maxCap,
            String minOrder) {

        LocalDateTime now = LocalDateTime.now(fixedClock);
        Promotion p = new Promotion();
        p.setId(1L);
        p.setCode(code);
        p.setName("Promo " + code);
        p.setDiscountType(type);
        p.setDiscountValue(new BigDecimal(value));
        p.setMaxDiscountAmount(maxCap != null ? new BigDecimal(maxCap) : null);
        p.setMinOrderAmount(new BigDecimal(minOrder));
        p.setStartAt(now.minusDays(5));
        p.setEndAt(now.plusDays(30));
        p.setUsageLimit(100);
        p.setUsedCount(0);
        p.setPerUserLimit(1);
        p.setActive(true);
        return p;
    }
}

