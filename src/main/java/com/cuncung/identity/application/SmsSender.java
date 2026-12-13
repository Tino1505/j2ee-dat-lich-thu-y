package com.cuncung.identity.application;

import java.util.Optional;

public interface SmsSender {

  void sendOtp(String phoneNumber, String otpCode);

  Optional<String> getLastSentOtpForDemo(String phoneNumber);
}
