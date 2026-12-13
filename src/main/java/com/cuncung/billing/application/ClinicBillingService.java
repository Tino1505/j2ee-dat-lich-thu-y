package com.cuncung.billing.application;

import com.cuncung.billing.domain.*;
import com.cuncung.billing.infrastructure.persistence.*;
import com.cuncung.clinical.domain.*;
import com.cuncung.clinical.infrastructure.persistence.*;
import com.cuncung.commerce.domain.*;
import com.cuncung.commerce.infrastructure.persistence.*;
import com.cuncung.customer.domain.*;
import com.cuncung.customer.infrastructure.persistence.*;
import com.cuncung.identity.domain.*;
import com.cuncung.identity.infrastructure.persistence.*;
import com.cuncung.platform.application.AuditService;
import com.cuncung.platform.domain.*;
import com.cuncung.platform.error.*;
import com.cuncung.platform.infrastructure.persistence.*;
import com.cuncung.platform.presentation.error.*;
import com.cuncung.scheduling.domain.*;
import com.cuncung.scheduling.domain.AppointmentStatus;
import com.cuncung.scheduling.infrastructure.persistence.*;
import java.time.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ClinicBillingService {
  private final com.cuncung.scheduling.application.AppointmentService appointmentLocks;

  private final AppointmentRepository appointments;
  private final ClinicReceiptRepository receipts;
  private final AuditService audit;
  private final Clock clock;

  @Transactional
  public void collect(Long id, Long staffId) {
    Appointment appointment = appointmentLocks.lockForUpdate(id);
    if (appointment.getStatus() != AppointmentStatus.COMPLETED)
      throw new BusinessException("Chỉ thu tiền dịch vụ đã hoàn tất.");
    if (receipts.findByAppointmentId(id).isPresent())
      throw new BusinessException("Lịch hẹn đã có phiếu thu.");
    ClinicReceipt receipt = new ClinicReceipt();
    receipt.setAppointmentId(id);
    receipt.setReceivedBy(staffId);
    receipt.setAmount(appointment.getPrice());
    receipts.save(receipt);
    appointment.setPaidAt(LocalDateTime.now(clock));
    appointment.setPaymentStatus(com.cuncung.billing.domain.PaymentStatus.PAID);
    audit.record(
        "CLINIC_PAYMENT_RECEIVED", "Appointment", id, appointment.getPrice().toPlainString());
  }

  @Transactional
  public void refund(Long id, String reason) {
    if (reason == null || reason.trim().length() < 10 || reason.length() > 255)
      throw new BusinessException("Ghi lý do hoàn tiền từ 10 đến 255 ký tự.");
    Appointment appointment = appointmentLocks.lockForUpdate(id);
    ClinicReceipt receipt =
        receipts
            .findByAppointmentId(id)
            .orElseThrow(() -> new BusinessException("Chưa có phiếu thu."));
    if (receipt.getRefundedAt() != null)
      throw new BusinessException("Phiếu thu đã được hoàn tiền.");
    receipt.setRefundedAt(LocalDateTime.now(clock));
    receipt.setRefundReason(reason.trim());
    appointment.setPaymentStatus(com.cuncung.billing.domain.PaymentStatus.REFUNDED);
    audit.record("CLINIC_PAYMENT_REFUNDED", "Appointment", id, reason);
  }
}
