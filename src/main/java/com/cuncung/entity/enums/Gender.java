package com.cuncung.entity.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Giới tính của khách hàng (ánh xạ cột customer_profiles.gender).
 */
@Getter
@RequiredArgsConstructor
public enum Gender {
    MALE("Nam"),
    FEMALE("Nữ"),
    OTHER("Khác");

    private final String displayName;
}

