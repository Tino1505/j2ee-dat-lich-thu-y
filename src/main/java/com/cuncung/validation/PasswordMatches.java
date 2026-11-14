package com.cuncung.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Annotation kiểm tra mật khẩu và xác nhận mật khẩu phải trùng khớp nhau.
 */
@Documented
@Constraint(validatedBy = PasswordMatchesValidator.class)
@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface PasswordMatches {

    String message() default "Mật khẩu xác nhận không khớp với mật khẩu đã nhập";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}

