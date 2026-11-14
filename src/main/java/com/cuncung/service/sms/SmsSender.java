package com.cuncung.service.sms;

import java.util.Optional;

/**
 * Giao diện gửi tin nhắn SMS chứa mã OTP xác thực số điện thoại.
 */
public interface SmsSender {

    void sendOtp(String phoneNumber, String otpCode);

    Optional<String> getLastSentOtpForDemo(String phoneNumber);
}

