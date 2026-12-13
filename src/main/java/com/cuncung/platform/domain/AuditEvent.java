package com.cuncung.platform.domain;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "audit_events")
@Getter
@Setter
@NoArgsConstructor
public class AuditEvent extends BaseEntity {
  @Column(nullable = false, length = 80)
  private String action;

  @Column(nullable = false, length = 80)
  private String targetType;

  private Long targetId;
  private Long actorId;

  @Column(length = 500)
  @org.hibernate.annotations.Nationalized
  private String detail;
}
