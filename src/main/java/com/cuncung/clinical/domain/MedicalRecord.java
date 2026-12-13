package com.cuncung.clinical.domain;

import com.cuncung.platform.domain.BaseEntity;
import com.cuncung.scheduling.domain.Appointment;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Nationalized;

@Entity
@Table(name = "medical_records")
@Getter
@Setter
@NoArgsConstructor
public class MedicalRecord extends BaseEntity {
  @jakarta.persistence.Version
  @Column(name = "version", nullable = false)
  private long version;

  @Column(nullable = false)
  private boolean finalized;

  @Column(name = "finalized_at")
  private java.time.LocalDateTime finalizedAt;

  @Column(name = "code", nullable = false, unique = true, length = 30)
  private String code;

  @OneToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "appointment_id", nullable = false, unique = true)
  private Appointment appointment;

  @Column(name = "weight_kg", precision = 5, scale = 2)
  private BigDecimal weightKg;

  @Column(name = "temperature_c", precision = 4, scale = 1)
  private BigDecimal temperatureC;

  @Nationalized
  @Column(name = "symptoms", nullable = false, length = 1000)
  private String symptoms;

  @Nationalized
  @Column(name = "diagnosis", nullable = false, length = 1000)
  private String diagnosis;

  @Nationalized
  @Column(name = "treatment", length = 2000)
  private String treatment;

  @Nationalized
  @Column(name = "notes", length = 1000)
  private String notes;

  @Column(name = "follow_up_date")
  private LocalDate followUpDate;
}
