package com.cuncung.platform.application;

import com.cuncung.identity.infrastructure.security.CustomUserDetails;
import com.cuncung.platform.domain.AuditEvent;
import com.cuncung.platform.infrastructure.persistence.AuditEventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuditService {
  private final AuditEventRepository repository;

  @Transactional
  public void record(String action, String type, Long targetId, String detail) {
    AuditEvent event = new AuditEvent();
    event.setAction(action);
    event.setTargetType(type);
    event.setTargetId(targetId);
    var authentication = SecurityContextHolder.getContext().getAuthentication();
    if (authentication != null && authentication.getPrincipal() instanceof CustomUserDetails user)
      event.setActorId(user.getId());
    event.setDetail(detail == null ? null : detail.substring(0, Math.min(500, detail.length())));
    repository.save(event);
  }
}
