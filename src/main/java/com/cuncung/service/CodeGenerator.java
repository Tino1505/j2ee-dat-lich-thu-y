package com.cuncung.service;

import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ThreadLocalRandom;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Tiện ích sinh mã định danh duy nhất cho:
 * - Đơn hàng   : ORD-yyyyMMdd-XXXX
 * - Lịch hẹn   : APT-yyyyMMdd-XXXX
 * - Hồ sơ khám : MR-yyyyMMdd-XXXX
 */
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
        int randomDigits = ThreadLocalRandom.current().nextInt(1000, 10000);
        return prefix + "-" + dateStr + "-" + randomDigits;
    }
}

