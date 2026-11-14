package com.cuncung.entity.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Loài thú cưng (ánh xạ cột pets.species và product_pet_details.species).
 */
@Getter
@RequiredArgsConstructor
public enum Species {
    DOG("Chó"),
    CAT("Mèo"),
    BIRD("Chim cảnh"),
    RABBIT("Thỏ"),
    HAMSTER("Hamster"),
    OTHER("Khác");

    private final String displayName;
}

