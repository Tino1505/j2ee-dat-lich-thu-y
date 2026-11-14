package com.cuncung.service;

import com.cuncung.dto.request.MedicalRecordRequest;
import com.cuncung.entity.Appointment;
import com.cuncung.entity.MedicalRecord;
import com.cuncung.entity.Pet;
import com.cuncung.entity.enums.AppointmentStatus;
import com.cuncung.entity.enums.ServiceType;
import com.cuncung.exception.AccessDeniedBusinessException;
import com.cuncung.exception.BusinessException;
import com.cuncung.exception.ResourceNotFoundException;
import com.cuncung.repository.AppointmentRepository;
import com.cuncung.repository.MedicalRecordRepository;
import com.cuncung.repository.PetRepository;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Dịch vụ xử lý Hồ sơ bệnh án (MedicalRecord) cho lịch khám thú y (VET_EXAM).
 * Tuân thủ BR-MR-01..BR-MR-04:
 * - Chỉ lập bệnh án cho lịch khám VET_EXAM đã CONFIRMED hoặc COMPLETED.
 * - Khi lưu bệnh án lần đầu, tự động chuyển trạng thái lịch hẹn sang COMPLETED.
 * - Đồng bộ cân nặng mới nhất vào hồ sơ thú cưng (Pet.weightKg).
 */
@Service
@RequiredArgsConstructor
public class MedicalRecordService {

    private final MedicalRecordRepository medicalRecordRepository;
    private final AppointmentRepository appointmentRepository;
    private final PetRepository petRepository;
    private final CodeGenerator codeGenerator;
    private final Clock clock;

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
            Long appointmentId,
            Long doctorId,
            MedicalRecordRequest request) {

        Appointment appointment = appointmentRepository.findWithDetailsById(appointmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy lịch hẹn #" + appointmentId));

        if (appointment.getDoctor() == null || !appointment.getDoctor().getId().equals(doctorId)) {
            throw new AccessDeniedBusinessException("Bạn chỉ có thể lập bệnh án cho lịch khám được phân công cho mình.");
        }

        return saveOrUpdateInternal(appointment, request);
    }

    @Transactional
    public MedicalRecord saveOrUpdateInternal(Appointment appointment, MedicalRecordRequest request) {
        if (appointment.getService().getServiceType() != ServiceType.VET_EXAM) {
            throw new BusinessException("Chỉ dịch vụ Khám thú y (VET_EXAM) mới có hồ sơ bệnh án (BR-MR-01).");
        }

        if (appointment.getStatus() != AppointmentStatus.CONFIRMED
                && appointment.getStatus() != AppointmentStatus.COMPLETED) {
            throw new BusinessException(
                    "Chỉ có thể lập hoặc cập nhật bệnh án khi lịch khám ở trạng thái Đã xác nhận hoặc Hoàn thành (BR-MR-02).");
        }

        if (request.getFollowUpDate() != null
                && request.getFollowUpDate().isBefore(appointment.getStartAt().toLocalDate())) {
            throw new BusinessException("Ngày hẹn tái khám không được nhỏ hơn ngày khám hiện tại.");
        }

        MedicalRecord record = medicalRecordRepository.findByAppointment_Id(appointment.getId())
                .orElseGet(() -> {
                    MedicalRecord created = new MedicalRecord();
                    created.setCode(codeGenerator.generateMedicalRecordCode());
                    created.setAppointment(appointment);
                    return created;
                });

        record.setWeightKg(request.getWeightKg());
        record.setTemperatureC(request.getTemperatureC());
        record.setSymptoms(request.getSymptoms().trim());
        record.setDiagnosis(request.getDiagnosis().trim());
        record.setTreatment(trimToNull(request.getTreatment()));
        record.setNotes(trimToNull(request.getNotes()));
        record.setFollowUpDate(request.getFollowUpDate());

        MedicalRecord saved = medicalRecordRepository.save(record);

        // Cập nhật cân nặng mới nhất vào hồ sơ thú cưng nếu bác sĩ có cân trong buổi khám
        if (request.getWeightKg() != null && appointment.getPet() != null) {
            Pet pet = appointment.getPet();
            pet.setWeightKg(request.getWeightKg());
            petRepository.save(pet);
        }

        // Tự động chuyển lịch hẹn sang COMPLETED khi lưu bệnh án
        if (appointment.getStatus() == AppointmentStatus.CONFIRMED) {
            LocalDateTime now = LocalDateTime.now(clock).truncatedTo(ChronoUnit.SECONDS);
            appointment.setStatus(AppointmentStatus.COMPLETED);
            appointment.setCompletedAt(now);
            appointmentRepository.save(appointment);
        }

        return saved;
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}

