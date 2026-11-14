package com.cuncung.entity.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Phân loại danh mục và sản phẩm đang bán (ánh xạ categories.product_type và products.product_type).
 * - GOODS: Hàng hóa (thức ăn, phụ kiện, đồ chơi, thuốc & vệ sinh)
 * - PET  : Thú cưng đang bán tại shop
 */
@Getter
@RequiredArgsConstructor
public enum ProductType {
    GOODS("Hàng hóa & Phụ kiện"),
    PET("Thú cưng đang bán");

    private final String displayName;
}

