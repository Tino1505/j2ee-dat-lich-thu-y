package com.cuncung.billing.domain;

import com.cuncung.platform.domain.BaseEntity;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.*;

@Entity
@Table(name = "clinic_receipts")
@Getter
@Setter
@NoArgsConstructor
public class ClinicReceipt extends BaseEntity {
  @Column(nullable = false, unique = true)
  private Long appointmentId;

  @Column(nullable = false)
  private Long receivedBy;

  @Column(nullable = false, precision = 18, scale = 2)
  private BigDecimal amount;

  private LocalDateTime refundedAt;

  @Column(length = 255)
  @org.hibernate.annotations.Nationalized
  private String refundReason;
}
