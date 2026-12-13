package com.cuncung.scheduling.domain;

import com.cuncung.clinical.domain.MedicalRecord;
import com.cuncung.customer.domain.Pet;
import com.cuncung.identity.domain.User;
import com.cuncung.platform.domain.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Nationalized;

@Entity
@Table(name = "appointments")
@Getter
@Setter
@NoArgsConstructor
public class Appointment extends BaseEntity {
  @jakarta.persistence.Version
  @Column(name = "version", nullable = false)
  private long version;

  @Column(name = "code", nullable = false, unique = true, length = 30)
  private String code;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "customer_id", nullable = false)
  private User customer;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "pet_id", nullable = false)
  private Pet pet;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "service_id", nullable = false)
  private ServiceItem service;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "doctor_id")
  private DoctorProfile doctor;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "resource_id")
  private ServiceResource resource;

  @Column(name = "start_at", nullable = false)
  private LocalDateTime startAt;

  @Column(name = "end_at", nullable = false)
  private LocalDateTime endAt;

  @Enumerated(EnumType.STRING)
  @Column(name = "status", nullable = false, length = 20)
  private AppointmentStatus status;

  @Column(name = "price", nullable = false, precision = 18, scale = 2)
  private BigDecimal price;

  @Nationalized
  @Column(name = "customer_note", length = 500)
  private String customerNote;

  @Nationalized
  @Column(name = "staff_note", length = 500)
  private String staffNote;

  @Nationalized
  @Column(name = "cancel_reason", length = 255)
  private String cancelReason;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "created_by", nullable = false)
  private User createdBy;

  @Column(name = "confirmed_at")
  private LocalDateTime confirmedAt;

  @Column(name = "checked_in_at")
  private LocalDateTime checkedInAt;

  @Enumerated(EnumType.STRING)
  @Column(name = "payment_status", nullable = false, length = 20)
  private com.cuncung.billing.domain.PaymentStatus paymentStatus =
      com.cuncung.billing.domain.PaymentStatus.UNPAID;

  @Column(name = "paid_at")
  private LocalDateTime paidAt;

  @Column(name = "completed_at")
  private LocalDateTime completedAt;

  @Column(name = "cancelled_at")
  private LocalDateTime cancelledAt;

  @OneToOne(mappedBy = "appointment", fetch = FetchType.LAZY)
  private MedicalRecord medicalRecord;
}
