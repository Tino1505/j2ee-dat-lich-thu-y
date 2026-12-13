package com.cuncung.identity.infrastructure.persistence;

import com.cuncung.identity.domain.PhoneVerificationCode;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PhoneVerificationCodeRepository
    extends JpaRepository<PhoneVerificationCode, Long> {

  Optional<PhoneVerificationCode> findFirstByUser_IdOrderByCreatedAtDesc(Long userId);
}
