package com.cuncung.billing.infrastructure.persistence;

import com.cuncung.billing.domain.ClinicReceipt;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClinicReceiptRepository extends JpaRepository<ClinicReceipt, Long> {
  @org.springframework.data.jpa.repository.Query(
      "SELECT COALESCE(SUM(r.amount),0) FROM ClinicReceipt r WHERE r.createdAt >= :start AND r.createdAt < :end")
  java.math.BigDecimal receivedBetween(java.time.LocalDateTime start, java.time.LocalDateTime end);

  @org.springframework.data.jpa.repository.Query(
      "SELECT COALESCE(SUM(r.amount),0) FROM ClinicReceipt r WHERE r.refundedAt >= :start AND r.refundedAt < :end")
  java.math.BigDecimal refundedBetween(java.time.LocalDateTime start, java.time.LocalDateTime end);

  Optional<ClinicReceipt> findByAppointmentId(Long appointmentId);
}
