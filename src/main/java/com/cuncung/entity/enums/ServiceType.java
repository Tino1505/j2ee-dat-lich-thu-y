package com.cuncung.entity.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Loại dịch vụ tại shop (ánh xạ cột services.service_type).
 * - VET_EXAM: Khám bệnh thú y (cần bác sĩ)
 * - GROOMING: Tắm, cắt tỉa, vệ sinh, spa (tính theo số chỗ khu grooming, không cần bác sĩ)
 */
@Getter
@RequiredArgsConstructor
public enum ServiceType {
    VET_EXAM("Khám bệnh thú y"),
    GROOMING("Dịch vụ tắm, cắt tỉa & spa");

    private final String displayName;
}

