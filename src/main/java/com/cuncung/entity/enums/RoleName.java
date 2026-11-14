package com.cuncung.entity.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Tên vai trò trong hệ thống (ánh xạ cột roles.name).
 */
@Getter
@RequiredArgsConstructor
public enum RoleName {
    ROLE_ADMIN("Quản trị viên"),
    ROLE_DOCTOR("Bác sĩ thú y"),
    ROLE_CUSTOMER("Khách hàng");

    private final String displayName;
}

