package com.cuncung.operations.application;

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
import com.cuncung.platform.domain.*;
import com.cuncung.platform.infrastructure.persistence.*;
import com.cuncung.scheduling.domain.*;
import com.cuncung.scheduling.infrastructure.persistence.*;
import java.time.*;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class OperationsService {
  private final AppointmentRepository appointments;
  private final DoctorProfileRepository doctors;
  private final MedicalRecordRepository records;
  private final UserRepository users;
  private final Clock clock;

  public record Snapshot(
      List<Appointment> appointments,
      long pending,
      long waiting,
      long completed,
      List<MedicalRecord> reminders) {}

  @Transactional(readOnly = true)
  public Snapshot day(LocalDate date, Long doctorUserId) {
    Long doctorId =
        doctorUserId == null ? null : doctors.findByUser_Id(doctorUserId).orElseThrow().getId();
    var list =
        appointments
            .findByStartAtGreaterThanEqualAndStartAtLessThanOrderByStartAtAsc(
                date.atStartOfDay(), date.plusDays(1).atStartOfDay())
            .stream()
            .filter(
                a ->
                    doctorId == null
                        || (a.getDoctor() != null && doctorId.equals(a.getDoctor().getId())))
            .toList();
    LocalDate today = LocalDate.now(clock);
    var reminders =
        records
            .findByFinalizedTrueAndFollowUpDateBetweenOrderByFollowUpDateAsc(
                today.minusDays(7), today.plusDays(7))
            .stream()
            .filter(
                r -> doctorId == null || doctorId.equals(r.getAppointment().getDoctor().getId()))
            .toList();
    return new Snapshot(
        list,
        list.stream().filter(a -> a.getStatus() == AppointmentStatus.PENDING).count(),
        list.stream().filter(a -> a.getStatus() == AppointmentStatus.CHECKED_IN).count(),
        list.stream().filter(a -> a.getStatus() == AppointmentStatus.COMPLETED).count(),
        reminders);
  }
}
