package com.cuncung.service.sms;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Triển khai SmsSender cho môi trường phát triển & demo đồ án:
 * In mã OTP 6 số nổi bật ra Console log và lưu tạm để hiển thị hộp gợi ý trên màn hình demo.
 */
@Component
@Slf4j
public class LogSmsSender implements SmsSender {

    private final Map<String, String> lastOtpByPhone = new ConcurrentHashMap<>();

    @Override
    public void sendOtp(String phoneNumber, String otpCode) {
        lastOtpByPhone.put(phoneNumber, otpCode);
        log.info("================================================================");
        log.info("[SMS OTP DEMO] Gửi tới SĐT {}: Mã xác thực của bạn là {}", phoneNumber, otpCode);
        log.info("================================================================");
    }

    @Override
    public Optional<String> getLastSentOtpForDemo(String phoneNumber) {
        if (phoneNumber == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(lastOtpByPhone.get(phoneNumber));
    }
}

