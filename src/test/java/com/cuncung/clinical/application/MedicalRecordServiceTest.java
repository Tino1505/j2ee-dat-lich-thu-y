package com.cuncung.clinical.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.cuncung.clinical.application.dto.request.MedicalRecordRequest;
import com.cuncung.clinical.domain.MedicalRecord;
import com.cuncung.clinical.infrastructure.persistence.MedicalRecordRepository;
import com.cuncung.customer.domain.Pet;
import com.cuncung.customer.infrastructure.persistence.PetRepository;
import com.cuncung.platform.application.AuditService;
import com.cuncung.platform.application.CodeGenerator;
import com.cuncung.platform.error.BusinessException;
import com.cuncung.scheduling.domain.Appointment;
import com.cuncung.scheduling.domain.AppointmentStatus;
import com.cuncung.scheduling.domain.DoctorProfile;
import com.cuncung.scheduling.domain.ServiceItem;
import com.cuncung.scheduling.domain.ServiceType;
import com.cuncung.scheduling.infrastructure.persistence.AppointmentRepository;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MedicalRecordServiceTest {

  @Mock private MedicalRecordRepository medicalRecordRepository;
  @Mock private AppointmentRepository appointmentRepository;
  @Mock private PetRepository petRepository;

  private MedicalRecordService medicalRecordService;
  private com.cuncung.scheduling.application.AppointmentService locks;

  @BeforeEach
  void setUp() {
    Clock fixedClock =
        Clock.fixed(Instant.parse("2026-11-14T03:00:00Z"), ZoneId.of("Asia/Ho_Chi_Minh"));
    locks = org.mockito.Mockito.mock(com.cuncung.scheduling.application.AppointmentService.class);
    medicalRecordService =
        new MedicalRecordService(
            locks,
            medicalRecordRepository,
            appointmentRepository,
            petRepository,
            new CodeGenerator(fixedClock),
            fixedClock,
            org.mockito.Mockito.mock(AuditService.class),
            org.mockito.Mockito.mock(
                com.cuncung.clinical.infrastructure.persistence.MedicalRecordRevisionRepository
                    .class));
  }

  @Test
  @DisplayName("Lưu bản nháp giữ trạng thái đang khám và không thay đổi cân nặng đã xác nhận")
  void savingDraftDoesNotCompleteAppointment() {
    Appointment apt = vetAppointment(10L, 1L, AppointmentStatus.IN_PROGRESS);
    when(locks.lockForUpdate(10L)).thenReturn(apt);
    when(medicalRecordRepository.findByAppointment_Id(10L)).thenReturn(Optional.empty());
    when(medicalRecordRepository.save(any(MedicalRecord.class)))
        .thenAnswer(inv -> inv.getArgument(0));

    MedicalRecordRequest req = new MedicalRecordRequest();
    req.setWeightKg(new BigDecimal("4.8"));
    req.setTemperatureC(new BigDecimal("38.5"));
    req.setSymptoms("Ho nhẹ");
    req.setDiagnosis("Viêm họng nhẹ");
    req.setTreatment("Uống kháng sinh 5 ngày");

    MedicalRecord saved = medicalRecordService.saveOrUpdateByDoctor(10L, 1L, req);

    assertThat(saved.getCode()).startsWith("MR-");
    assertThat(apt.getStatus()).isEqualTo(AppointmentStatus.IN_PROGRESS);
    assertThat(apt.getPet().getWeightKg()).isEqualByComparingTo("4.2");
    org.mockito.Mockito.verifyNoInteractions(petRepository);
  }

  @Test
  @DisplayName("Chặn lập bệnh án cho dịch vụ Grooming (BR-MR-01)")
  void blockMedicalRecordForGroomingService() {
    Appointment apt = vetAppointment(11L, 1L, AppointmentStatus.IN_PROGRESS);
    apt.getService().setServiceType(ServiceType.GROOMING);
    when(locks.lockForUpdate(11L)).thenReturn(apt);

    MedicalRecordRequest req = new MedicalRecordRequest();
    req.setSymptoms("Test");
    req.setDiagnosis("Test");

    assertThatThrownBy(() -> medicalRecordService.saveOrUpdateByDoctor(11L, 1L, req))
        .isInstanceOf(BusinessException.class)
        .hasMessageContaining("Khám thú y");
  }

  @Test
  @DisplayName("Chặn lập bệnh án khi lịch hẹn đang ở trạng thái PENDING (BR-MR-02)")
  void blockMedicalRecordWhenAppointmentPending() {
    Appointment apt = vetAppointment(12L, 1L, AppointmentStatus.PENDING);
    when(locks.lockForUpdate(12L)).thenReturn(apt);

    MedicalRecordRequest req = new MedicalRecordRequest();
    req.setSymptoms("Test");
    req.setDiagnosis("Test");

    assertThatThrownBy(() -> medicalRecordService.saveOrUpdateByDoctor(12L, 1L, req))
        .isInstanceOf(BusinessException.class)
        .hasMessageContaining("bắt đầu khám");
  }

  private Appointment vetAppointment(Long id, Long doctorId, AppointmentStatus status) {
    DoctorProfile doc = new DoctorProfile();
    doc.setId(doctorId);

    ServiceItem service = new ServiceItem();
    service.setServiceType(ServiceType.VET_EXAM);

    Pet pet = new Pet();
    pet.setId(1L);
    pet.setName("Milo");
    pet.setWeightKg(new BigDecimal("4.2"));

    Appointment apt = new Appointment();
    apt.setId(id);
    apt.setDoctor(doc);
    apt.setService(service);
    apt.setPet(pet);
    apt.setStatus(status);
    apt.setStartAt(LocalDateTime.of(2026, 11, 14, 9, 0));
    return apt;
  }
}
