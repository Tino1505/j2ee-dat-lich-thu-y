package com.cuncung.identity.infrastructure.sms;

import com.cuncung.identity.application.SmsSender;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@org.springframework.context.annotation.Profile({"demo", "test"})
@Slf4j
public class LogSmsSender implements SmsSender {

  private final Map<String, String> lastOtpByPhone = new ConcurrentHashMap<>();

  @Override
  public void sendOtp(String phoneNumber, String otpCode) {
    lastOtpByPhone.put(phoneNumber, otpCode);
  }

  @Override
  public Optional<String> getLastSentOtpForDemo(String phoneNumber) {
    if (phoneNumber == null) {
      return Optional.empty();
    }
    return Optional.ofNullable(lastOtpByPhone.get(phoneNumber));
  }
}
