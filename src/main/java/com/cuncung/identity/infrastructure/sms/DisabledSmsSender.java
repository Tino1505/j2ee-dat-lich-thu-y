package com.cuncung.identity.infrastructure.sms;

import com.cuncung.identity.application.SmsSender;
import com.cuncung.platform.error.BusinessException;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("!demo & !test")
public class DisabledSmsSender implements SmsSender {
  @Override
  public java.util.Optional<String> getLastSentOtpForDemo(String phone) {
    return java.util.Optional.empty();
  }

  @Override
  public void sendOtp(String phoneNumber, String otpCode) {
    throw new BusinessException(
        "Vui lòng xác nhận số điện thoại trực tiếp với nhân viên tại quầy.");
  }
}
