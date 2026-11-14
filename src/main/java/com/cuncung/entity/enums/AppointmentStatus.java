package com.cuncung.entity.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Trạng thái lịch hẹn khám bệnh / dịch vụ grooming (ánh xạ cột appointments.status).
 */
@Getter
@RequiredArgsConstructor
public enum AppointmentStatus {
    PENDING("Chờ xác nhận"),
    CONFIRMED("Đã xác nhận"),
    COMPLETED("Đã hoàn thành"),
    CANCELLED("Đã hủy"),
    NO_SHOW("Khách không đến");

    private final String displayName;
}

