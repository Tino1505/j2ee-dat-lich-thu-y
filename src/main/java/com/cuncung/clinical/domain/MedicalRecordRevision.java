package com.cuncung.clinical.domain;

import com.cuncung.platform.domain.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "medical_record_revisions")
@Getter
@Setter
@NoArgsConstructor
public class MedicalRecordRevision extends BaseEntity {
  @Column(nullable = false)
  private Long recordId;

  @Column(nullable = false)
  private Long authorId;

  @Column(nullable = false, length = 255)
  @org.hibernate.annotations.Nationalized
  private String reason;

  @Column(nullable = false, length = 6000)
  @org.hibernate.annotations.Nationalized
  private String snapshot;
}
