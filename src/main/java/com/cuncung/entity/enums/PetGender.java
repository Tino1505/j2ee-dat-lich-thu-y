package com.cuncung.entity.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Giới tính của thú cưng (ánh xạ cột pets.gender và product_pet_details.gender).
 */
@Getter
@RequiredArgsConstructor
public enum PetGender {
    MALE("Đực"),
    FEMALE("Cái"),
    UNKNOWN("Chưa rõ");

    private final String displayName;
}

