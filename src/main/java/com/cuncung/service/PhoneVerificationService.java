package com.cuncung.service;

import com.cuncung.config.AppProperties;
import com.cuncung.entity.PhoneVerificationCode;
import com.cuncung.entity.User;
import com.cuncung.exception.BusinessException;
import com.cuncung.repository.PhoneVerificationCodeRepository;
import com.cuncung.repository.UserRepository;
import com.cuncung.service.sms.SmsSender;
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

/**
 * Dịch vụ gửi và xác thực mã OTP 6 chữ số (BR-ACC-03 -> BR-ACC-06):
 * - Hạn sử dụng OTP: 5 phút
 * - Số lần nhập sai tối đa: 5 lần
 * - Thời gian chờ giữa 2 lần gửi lại (cooldown): 60 giây
 */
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
    public String sendOtp(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("Không tìm thấy tài khoản người dùng."));

        if (user.getPhone() == null || user.getPhone().isBlank()) {
            throw new BusinessException("Tài khoản chưa có số điện thoại để gửi mã OTP.");
        }
        if (user.isPhoneVerified()) {
            throw new BusinessException("Số điện thoại của bạn đã được xác thực trước đó.");
        }

        LocalDateTime now = LocalDateTime.now(clock).truncatedTo(ChronoUnit.SECONDS);
        int cooldownSeconds = appProperties.getOtp().getResendCooldownSeconds();

        Optional<PhoneVerificationCode> latestOpt = codeRepository.findFirstByUser_IdOrderByCreatedAtDesc(userId);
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
        return rawOtp;
    }

    @Transactional( noRollbackFor = BusinessException.class )
    public void verifyOtp(Long userId, String inputOtp) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("Không tìm thấy tài khoản người dùng."));

        if (user.isPhoneVerified()) {
            return;
        }

        PhoneVerificationCode latest = codeRepository.findFirstByUser_IdOrderByCreatedAtDesc(userId)
                .orElseThrow(() -> new BusinessException("Bạn chưa yêu cầu gửi mã OTP. Vui lòng bấm 'Gửi mã OTP'."));

        if (latest.getUsedAt() != null) {
            throw new BusinessException("Mã OTP này đã được sử dụng. Vui lòng gửi mã mới.");
        }

        int maxAttempts = appProperties.getOtp().getMaxAttempts();
        if (latest.getAttemptCount() >= maxAttempts) {
            throw new BusinessException(
                    "Bạn đã nhập sai quá " + maxAttempts + " lần. Vui lòng bấm 'Gửi mã OTP' để nhận mã mới.");
        }

        LocalDateTime now = LocalDateTime.now(clock).truncatedTo(ChronoUnit.SECONDS);
        if (now.isAfter(latest.getExpiresAt())) {
            throw new BusinessException("Mã OTP đã hết hạn (quá 5 phút). Vui lòng bấm 'Gửi mã OTP' để nhận mã mới.");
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

