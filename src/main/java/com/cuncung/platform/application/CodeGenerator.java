package com.cuncung.platform.application;

import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CodeGenerator {

  private static final DateTimeFormatter DATE_PART = DateTimeFormatter.ofPattern("yyyyMMdd");

  private final Clock clock;

  public String generateOrderCode() {
    return generate("ORD");
  }

  public String generateAppointmentCode() {
    return generate("APT");
  }

  public String generateMedicalRecordCode() {
    return generate("MR");
  }

  private String generate(String prefix) {
    String dateStr = LocalDate.now(clock).format(DATE_PART);
    String randomDigits =
        java.util
            .UUID
            .randomUUID()
            .toString()
            .replace("-", "")
            .substring(0, 16)
            .toUpperCase(java.util.Locale.ROOT);
    return prefix + "-" + dateStr + "-" + randomDigits;
  }
}
