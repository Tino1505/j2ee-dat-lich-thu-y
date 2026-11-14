package com.cuncung.entity.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Loại giảm giá của mã khuyến mãi (ánh xạ cột promotions.discount_type).
 */
@Getter
@RequiredArgsConstructor
public enum DiscountType {
    PERCENT("Giảm theo %"),
    FIXED("Giảm số tiền cố định");

    private final String displayName;
}

