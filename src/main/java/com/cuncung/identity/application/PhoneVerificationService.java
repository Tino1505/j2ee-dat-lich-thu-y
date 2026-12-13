package com.cuncung.identity.application;

import com.cuncung.identity.domain.PhoneVerificationCode;
import com.cuncung.identity.domain.User;
import com.cuncung.identity.infrastructure.persistence.PhoneVerificationCodeRepository;
import com.cuncung.identity.infrastructure.persistence.UserRepository;
import com.cuncung.platform.error.BusinessException;
import com.cuncung.platform.infrastructure.config.AppProperties;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PhoneVerificationService {

  private static final SecureRandom RANDOM = new SecureRandom();

  private final PhoneVerificationCodeRepository codeRepository;
  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;
  private final SmsSender smsSender;
  private final AppProperties appProperties;
  private final Clock clock;

  @Transactional
  public void sendOtp(Long userId) {
    User user =
        userRepository
            .findByIdForUpdate(userId)
            .orElseThrow(() -> new BusinessException("Không tìm thấy tài khoản người dùng."));

    if (user.getPhone() == null || user.getPhone().isBlank()) {
      throw new BusinessException("Tài khoản chưa có số điện thoại để gửi mã OTP.");
    }
    if (user.isPhoneVerified()) {
      throw new BusinessException("Số điện thoại của bạn đã được xác thực trước đó.");
    }

    LocalDateTime now = LocalDateTime.now(clock).truncatedTo(ChronoUnit.SECONDS);
    int cooldownSeconds = appProperties.getOtp().getResendCooldownSeconds();

    Optional<PhoneVerificationCode> latestOpt =
        codeRepository.findFirstByUser_IdOrderByCreatedAtDesc(userId);
    if (latestOpt.isPresent()) {
      PhoneVerificationCode latest = latestOpt.get();
      long elapsedSeconds = Duration.between(latest.getCreatedAt(), now).getSeconds();
      if (elapsedSeconds < cooldownSeconds) {
        long remaining = cooldownSeconds - elapsedSeconds;
        throw new BusinessException(
            "Vui lòng đợi " + remaining + " giây nữa trước khi yêu cầu gửi lại mã OTP.");
      }
    }

    String rawOtp = String.format("%06d", RANDOM.nextInt(1_000_000));
    PhoneVerificationCode record = new PhoneVerificationCode();
    record.setUser(user);
    record.setPhone(user.getPhone());
    record.setCodeHash(passwordEncoder.encode(rawOtp));
    record.setExpiresAt(now.plusMinutes(appProperties.getOtp().getExpireMinutes()));
    record.setAttemptCount(0);
    record.setCreatedAt(now);
    codeRepository.save(record);

    smsSender.sendOtp(user.getPhone(), rawOtp);
  }

  @Transactional(noRollbackFor = BusinessException.class)
  public void verifyOtp(Long userId, String inputOtp) {
    User user =
        userRepository
            .findByIdForUpdate(userId)
            .orElseThrow(() -> new BusinessException("Không tìm thấy tài khoản người dùng."));

    if (user.isPhoneVerified()) {
      return;
    }

    PhoneVerificationCode latest =
        codeRepository
            .findFirstByUser_IdOrderByCreatedAtDesc(userId)
            .orElseThrow(
                () ->
                    new BusinessException(
                        "Bạn chưa yêu cầu gửi mã OTP. Vui lòng bấm 'Gửi mã OTP'."));

    if (!java.util.Objects.equals(latest.getPhone(), user.getPhone())) {
      throw new BusinessException("Số điện thoại đã thay đổi. Vui lòng yêu cầu mã mới.");
    }
    if (latest.getUsedAt() != null) {
      throw new BusinessException("Mã OTP này đã được sử dụng. Vui lòng gửi mã mới.");
    }

    int maxAttempts = appProperties.getOtp().getMaxAttempts();
    if (latest.getAttemptCount() >= maxAttempts) {
      throw new BusinessException(
          "Bạn đã nhập sai quá " + maxAttempts + " lần. Vui lòng bấm 'Gửi mã OTP' để nhận mã mới.");
    }

    LocalDateTime now = LocalDateTime.now(clock).truncatedTo(ChronoUnit.SECONDS);
    if (!now.isBefore(latest.getExpiresAt())) {
      throw new BusinessException(
          "Mã OTP đã hết hạn (quá 5 phút). Vui lòng bấm 'Gửi mã OTP' để nhận mã mới.");
    }

    if (!passwordEncoder.matches(inputOtp.trim(), latest.getCodeHash())) {
      int attempts = latest.getAttemptCount() + 1;
      latest.setAttemptCount(attempts);
      codeRepository.save(latest);
      int remaining = Math.max(0, maxAttempts - attempts);
      throw new BusinessException(
          "Mã OTP không chính xác. Bạn còn " + remaining + " lần thử cho mã này.");
    }

    latest.setUsedAt(now);
    codeRepository.save(latest);

    user.setPhoneVerified(true);
    user.setPhoneVerifiedAt(now);
    userRepository.save(user);
  }

  public Optional<String> getDemoOtp(String phone) {
    return smsSender.getLastSentOtpForDemo(phone);
  }
}
