package com.cuncung.repository;

import com.cuncung.entity.PhoneVerificationCode;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository truy vấn bảng phone_verification_codes.
 */
public interface PhoneVerificationCodeRepository extends JpaRepository<PhoneVerificationCode, Long> {

    Optional<PhoneVerificationCode> findFirstByUser_IdOrderByCreatedAtDesc(Long userId);
}

