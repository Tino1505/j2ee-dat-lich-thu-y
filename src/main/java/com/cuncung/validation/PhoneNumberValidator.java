package com.cuncung.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.util.regex.Pattern;

/**
 * Bộ kiểm tra định dạng số điện thoại Việt Nam cho @PhoneNumber.
 */
public class PhoneNumberValidator implements ConstraintValidator<PhoneNumber, String> {

    private static final Pattern VN_PHONE_PATTERN = Pattern.compile("^0[35789][0-9]{8}$");

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.isBlank()) {
            return true; // Để @NotBlank xử lý trường rỗng riêng
        }
        return VN_PHONE_PATTERN.matcher(value.trim()).matches();
    }
}

