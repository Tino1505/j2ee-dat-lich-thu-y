package com.cuncung.identity.application;

import com.cuncung.identity.infrastructure.persistence.UserRepository;
import com.cuncung.platform.application.AuditService;
import com.cuncung.platform.error.BusinessException;
import java.time.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ContactVerificationService {
  private final UserRepository users;
  private final AuditService audit;
  private final Clock clock;

  @Transactional
  public void verifyAtDesk(Long id, String note) {
    if (note == null || note.trim().length() < 10 || note.length() > 255)
      throw new BusinessException("Ghi căn cứ xác nhận từ 10 đến 255 ký tự.");
    var user = users.findByIdForUpdate(id).orElseThrow();
    if (user.getPhone() == null || user.getPhone().isBlank())
      throw new BusinessException("Hồ sơ chưa có số điện thoại.");
    user.setPhoneVerified(true);
    user.setPhoneVerifiedAt(LocalDateTime.now(clock));
    audit.record("CONTACT_VERIFIED_AT_DESK", "User", id, note);
  }
}
