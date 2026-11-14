package com.cuncung.entity.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Phương thức thanh toán đơn hàng (ánh xạ cột orders.payment_method).
 */
@Getter
@RequiredArgsConstructor
public enum PaymentMethod {
    COD("Thanh toán khi nhận hàng (COD)"),
    PAY_AT_STORE("Thanh toán tại cửa hàng");

    private final String displayName;
}

