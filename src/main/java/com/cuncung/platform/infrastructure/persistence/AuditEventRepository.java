package com.cuncung.platform.infrastructure.persistence;

import com.cuncung.platform.domain.AuditEvent;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuditEventRepository extends JpaRepository<AuditEvent, Long> {
  List<AuditEvent> findTop50ByOrderByIdDesc();
}
