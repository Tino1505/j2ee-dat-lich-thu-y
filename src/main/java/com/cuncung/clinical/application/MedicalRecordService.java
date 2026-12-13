package com.cuncung.clinical.application;

import com.cuncung.clinical.application.dto.request.MedicalRecordRequest;
import com.cuncung.clinical.domain.MedicalRecord;
import com.cuncung.clinical.infrastructure.persistence.MedicalRecordRepository;
import com.cuncung.customer.infrastructure.persistence.PetRepository;
import com.cuncung.platform.application.AuditService;
import com.cuncung.platform.application.CodeGenerator;
import com.cuncung.platform.error.AccessDeniedBusinessException;
import com.cuncung.platform.error.BusinessException;
import com.cuncung.scheduling.domain.Appointment;
import com.cuncung.scheduling.domain.AppointmentStatus;
import com.cuncung.scheduling.domain.ServiceType;
import com.cuncung.scheduling.infrastructure.persistence.AppointmentRepository;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MedicalRecordService {
  private final com.cuncung.scheduling.application.AppointmentService appointmentLocks;

  private final MedicalRecordRepository medicalRecordRepository;
  private final AppointmentRepository appointmentRepository;
  private final PetRepository petRepository;
  private final CodeGenerator codeGenerator;
  private final Clock clock;
  private final AuditService auditService;
  private final com.cuncung.clinical.infrastructure.persistence.MedicalRecordRevisionRepository
      revisionRepository;

  @Transactional(readOnly = true)
  public List<MedicalRecord> getRecordsByDoctor(Long doctorId) {
    return medicalRecordRepository.findByAppointment_Doctor_IdOrderByCreatedAtDesc(doctorId);
  }

  @Transactional(readOnly = true)
  public List<MedicalRecord> getRecordsByPet(Long petId) {
    return medicalRecordRepository.findByAppointment_Pet_IdOrderByCreatedAtDesc(petId);
  }

  @Transactional
  public MedicalRecord saveOrUpdateByDoctor(
      Long appointmentId, Long doctorId, MedicalRecordRequest request) {

    Appointment appointment = appointmentLocks.lockForUpdate(appointmentId);

    if (appointment.getDoctor() == null || !appointment.getDoctor().getId().equals(doctorId)) {
      throw new AccessDeniedBusinessException(
          "Bạn chỉ có thể lập bệnh án cho lịch khám được phân công cho mình.");
    }

    return saveOrUpdateInternal(appointment, request);
  }

  private MedicalRecord saveOrUpdateInternal(
      Appointment appointment, MedicalRecordRequest request) {
    if (appointment.getService().getServiceType() != ServiceType.VET_EXAM) {
      throw new BusinessException("Chỉ dịch vụ Khám thú y (VET_EXAM) mới có hồ sơ bệnh án.");
    }

    if (appointment.getStatus() != AppointmentStatus.IN_PROGRESS
        && appointment.getStatus() != AppointmentStatus.COMPLETED) {
      throw new BusinessException("Chỉ lưu bệnh án sau khi bắt đầu khám.");
    }

    if (request.getFollowUpDate() != null
        && request.getFollowUpDate().isBefore(appointment.getStartAt().toLocalDate())) {
      throw new BusinessException("Ngày hẹn tái khám không được nhỏ hơn ngày khám hiện tại.");
    }

    MedicalRecord record =
        medicalRecordRepository
            .findByAppointment_Id(appointment.getId())
            .orElseGet(
                () -> {
                  MedicalRecord created = new MedicalRecord();
                  created.setCode(codeGenerator.generateMedicalRecordCode());
                  created.setAppointment(appointment);
                  return created;
                });

    if (record.isFinalized())
      throw new BusinessException(
          "Bệnh án đã chốt. Hãy mở bản điều chỉnh và ghi lý do trước khi sửa.");
    record.setWeightKg(request.getWeightKg());
    record.setTemperatureC(request.getTemperatureC());
    record.setSymptoms(request.getSymptoms() == null ? "" : request.getSymptoms().trim());
    record.setDiagnosis(request.getDiagnosis() == null ? "" : request.getDiagnosis().trim());
    record.setTreatment(trimToNull(request.getTreatment()));
    record.setNotes(trimToNull(request.getNotes()));
    record.setFollowUpDate(request.getFollowUpDate());

    MedicalRecord saved = medicalRecordRepository.save(record);

    auditService.record("MEDICAL_DRAFT_SAVED", "MedicalRecord", saved.getId(), saved.getCode());
    return saved;
  }

  @Transactional
  public MedicalRecord finalizeByDoctor(Long appointmentId, Long doctorId) {
    Appointment appointment = lockOwned(appointmentId, doctorId);
    if (appointment.getStatus() != AppointmentStatus.IN_PROGRESS
        && appointment.getStatus() != AppointmentStatus.COMPLETED) {
      throw new BusinessException("Bắt đầu khám trước khi chốt bệnh án.");
    }
    if (LocalDateTime.now(clock).isBefore(appointment.getStartAt()))
      throw new BusinessException("Chưa đến giờ khám.");
    MedicalRecord record =
        medicalRecordRepository
            .findByAppointment_Id(appointmentId)
            .orElseThrow(() -> new BusinessException("Lưu bệnh án trước khi chốt."));
    if (record.isFinalized()) throw new BusinessException("Bệnh án đã chốt.");
    if (record.getSymptoms().isBlank() || record.getDiagnosis().isBlank())
      throw new BusinessException("Điền triệu chứng và chẩn đoán trước khi chốt bệnh án.");
    record.setFinalized(true);
    record.setFinalizedAt(LocalDateTime.now(clock));
    appointment.setStatus(AppointmentStatus.COMPLETED);
    appointment.setCompletedAt(LocalDateTime.now(clock));
    boolean hasNewer =
        medicalRecordRepository
            .findByAppointment_Pet_IdOrderByCreatedAtDesc(appointment.getPet().getId())
            .stream()
            .anyMatch(
                other ->
                    other.isFinalized()
                        && other.getAppointment().getStartAt().isAfter(appointment.getStartAt())
                        && other.getWeightKg() != null);
    if (record.getWeightKg() != null && !hasNewer) {
      appointment.getPet().setWeightKg(record.getWeightKg());
      petRepository.save(appointment.getPet());
    }
    auditService.record("MEDICAL_FINALIZED", "MedicalRecord", record.getId(), record.getCode());
    return medicalRecordRepository.save(record);
  }

  @Transactional
  public void openAmendment(Long appointmentId, Long doctorId, String reason) {
    if (reason == null || reason.trim().length() < 10 || reason.length() > 255) {
      throw new BusinessException("Ghi lý do điều chỉnh từ 10 đến 255 ký tự.");
    }
    Appointment appointment = lockOwned(appointmentId, doctorId);
    MedicalRecord record =
        medicalRecordRepository.findByAppointment_Id(appointmentId).orElseThrow();
    if (!record.isFinalized()) throw new BusinessException("Bệnh án đang có bản nháp.");
    com.cuncung.clinical.domain.MedicalRecordRevision revision =
        new com.cuncung.clinical.domain.MedicalRecordRevision();
    revision.setRecordId(record.getId());
    revision.setAuthorId(doctorId);
    revision.setReason(reason.trim());
    revision.setSnapshot(
        "Triệu chứng: "
            + record.getSymptoms()
            + "\nChẩn đoán: "
            + record.getDiagnosis()
            + "\nĐiều trị: "
            + record.getTreatment()
            + "\nGhi chú: "
            + record.getNotes()
            + "\nCân nặng: "
            + record.getWeightKg()
            + "\nNhiệt độ: "
            + record.getTemperatureC()
            + "\nTái khám: "
            + record.getFollowUpDate());
    revisionRepository.save(revision);
    record.setFinalized(false);
    auditService.record("MEDICAL_AMENDMENT_OPENED", "MedicalRecord", record.getId(), reason);
  }

  private Appointment lockOwned(Long appointmentId, Long doctorId) {
    Appointment appointment = appointmentLocks.lockForUpdate(appointmentId);
    if (appointment.getDoctor() == null || !appointment.getDoctor().getId().equals(doctorId))
      throw new AccessDeniedBusinessException(
          "Bệnh án không thuộc lịch khám được phân công cho bạn.");
    return appointment;
  }

  private String trimToNull(String value) {
    if (value == null) {
      return null;
    }
    String trimmed = value.trim();
    return trimmed.isEmpty() ? null : trimmed;
  }
}
