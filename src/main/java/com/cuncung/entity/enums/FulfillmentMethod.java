package com.cuncung.entity.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Hình thức nhận hàng của đơn mua hàng (ánh xạ cột orders.fulfillment_method).
 * - DELIVERY: Giao hàng tận nơi (COD, phí ship cố định 30.000đ ở MVP)
 * - IN_STORE: Hẹn giờ đến shop nhận và thanh toán trực tiếp tại quầy
 */
@Getter
@RequiredArgsConstructor
public enum FulfillmentMethod {
    DELIVERY("Giao hàng tận nơi"),
    IN_STORE("Hẹn đến shop nhận");

    private final String displayName;
}

