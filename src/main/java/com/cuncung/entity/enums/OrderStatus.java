package com.cuncung.entity.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Trạng thái đơn hàng (ánh xạ cột orders.status).
 * - Đơn DELIVERY: PENDING -> CONFIRMED -> SHIPPING -> DELIVERED (hoặc CANCELLED)
 * - Đơn IN_STORE: PENDING -> CONFIRMED -> COMPLETED (hoặc CANCELLED)
 */
@Getter
@RequiredArgsConstructor
public enum OrderStatus {
    PENDING("Chờ xác nhận"),
    CONFIRMED("Đã xác nhận"),
    SHIPPING("Đang giao hàng"),
    DELIVERED("Đã giao hàng"),
    COMPLETED("Đã nhận tại shop"),
    CANCELLED("Đã hủy");

    private final String displayName;
}

