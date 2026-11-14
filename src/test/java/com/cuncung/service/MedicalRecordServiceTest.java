package com.cuncung.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.cuncung.dto.request.MedicalRecordRequest;
import com.cuncung.entity.Appointment;
import com.cuncung.entity.DoctorProfile;
import com.cuncung.entity.MedicalRecord;
import com.cuncung.entity.Pet;
import com.cuncung.entity.ServiceItem;
import com.cuncung.entity.enums.AppointmentStatus;
import com.cuncung.entity.enums.ServiceType;
import com.cuncung.exception.BusinessException;
import com.cuncung.repository.AppointmentRepository;
import com.cuncung.repository.MedicalRecordRepository;
import com.cuncung.repository.PetRepository;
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

    @Mock
    private MedicalRecordRepository medicalRecordRepository;
    @Mock
    private AppointmentRepository appointmentRepository;
    @Mock
    private PetRepository petRepository;

    private MedicalRecordService medicalRecordService;

    @BeforeEach
    void setUp() {
        Clock fixedClock = Clock.fixed(Instant.parse("2026-11-14T03:00:00Z"), ZoneId.of("Asia/Ho_Chi_Minh"));
        medicalRecordService = new MedicalRecordService(
                medicalRecordRepository,
                appointmentRepository,
                petRepository,
                new CodeGenerator(fixedClock),
                fixedClock);
    }

    @Test
    @DisplayName("Lưu bệnh án cho lịch CONFIRMED thành công: tự động chuyển lịch sang COMPLETED và cập nhật cân nặng thú cưng")
    void saveMedicalRecordTransitionsAppointmentToCompleted() {
        Appointment apt = vetAppointment(10L, 1L, AppointmentStatus.CONFIRMED);
        when(appointmentRepository.findWithDetailsById(10L)).thenReturn(Optional.of(apt));
        when(medicalRecordRepository.findByAppointment_Id(10L)).thenReturn(Optional.empty());
        when(medicalRecordRepository.save(any(MedicalRecord.class))).thenAnswer(inv -> inv.getArgument(0));

        MedicalRecordRequest req = new MedicalRecordRequest();
        req.setWeightKg(new BigDecimal("4.8"));
        req.setTemperatureC(new BigDecimal("38.5"));
        req.setSymptoms("Ho nhẹ");
        req.setDiagnosis("Viêm họng nhẹ");
        req.setTreatment("Uống kháng sinh 5 ngày");

        MedicalRecord saved = medicalRecordService.saveOrUpdateByDoctor(10L, 1L, req);

        assertThat(saved.getCode()).startsWith("MR-");
        assertThat(apt.getStatus()).isEqualTo(AppointmentStatus.COMPLETED);
        assertThat(apt.getPet().getWeightKg()).isEqualByComparingTo("4.8");
        verify(petRepository).save(apt.getPet());
        verify(appointmentRepository).save(apt);
    }

    @Test
    @DisplayName("Chặn lập bệnh án cho dịch vụ Grooming (BR-MR-01)")
    void blockMedicalRecordForGroomingService() {
        Appointment apt = vetAppointment(11L, 1L, AppointmentStatus.CONFIRMED);
        apt.getService().setServiceType(ServiceType.GROOMING);
        when(appointmentRepository.findWithDetailsById(11L)).thenReturn(Optional.of(apt));

        MedicalRecordRequest req = new MedicalRecordRequest();
        req.setSymptoms("Test");
        req.setDiagnosis("Test");

        assertThatThrownBy(() -> medicalRecordService.saveOrUpdateByDoctor(11L, 1L, req))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("BR-MR-01");
    }

    @Test
    @DisplayName("Chặn lập bệnh án khi lịch hẹn đang ở trạng thái PENDING (BR-MR-02)")
    void blockMedicalRecordWhenAppointmentPending() {
        Appointment apt = vetAppointment(12L, 1L, AppointmentStatus.PENDING);
        when(appointmentRepository.findWithDetailsById(12L)).thenReturn(Optional.of(apt));

        MedicalRecordRequest req = new MedicalRecordRequest();
        req.setSymptoms("Test");
        req.setDiagnosis("Test");

        assertThatThrownBy(() -> medicalRecordService.saveOrUpdateByDoctor(12L, 1L, req))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("BR-MR-02");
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

