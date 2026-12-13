package com.cuncung.identity.application.validation;

import com.cuncung.identity.application.dto.request.RegisterRequest;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.util.Objects;

public class PasswordMatchesValidator
    implements ConstraintValidator<PasswordMatches, RegisterRequest> {

  @Override
  public boolean isValid(RegisterRequest request, ConstraintValidatorContext context) {
    if (request == null) {
      return true;
    }
    boolean matched = Objects.equals(request.getPassword(), request.getConfirmPassword());
    if (!matched) {
      context.disableDefaultConstraintViolation();
      context
          .buildConstraintViolationWithTemplate(context.getDefaultConstraintMessageTemplate())
          .addPropertyNode("confirmPassword")
          .addConstraintViolation();
    }
    return matched;
  }
}
