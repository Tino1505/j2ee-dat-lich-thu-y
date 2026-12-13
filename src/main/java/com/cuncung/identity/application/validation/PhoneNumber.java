package com.cuncung.identity.application.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Documented
@Constraint(validatedBy = PhoneNumberValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface PhoneNumber {

  String message() default "Số điện thoại phải gồm 10 chữ số (bắt đầu bằng 03, 05, 07, 08 hoặc 09)";

  Class<?>[] groups() default {};

  Class<? extends Payload>[] payload() default {};
}
