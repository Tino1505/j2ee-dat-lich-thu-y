package com.cuncung.repository;

import com.cuncung.entity.MedicalRecord;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository truy vấn bảng medical_records (hồ sơ khám bệnh).
 */
public interface MedicalRecordRepository extends JpaRepository<MedicalRecord, Long> {

    @EntityGraph(attributePaths = {"appointment", "appointment.pet", "appointment.customer", "appointment.service", "appointment.doctor", "appointment.doctor.user"})
    Optional<MedicalRecord> findWithDetailsById(Long id);

    @EntityGraph(attributePaths = {"appointment", "appointment.pet", "appointment.customer", "appointment.service", "appointment.doctor", "appointment.doctor.user"})
    Optional<MedicalRecord> findByAppointment_Id(Long appointmentId);

    @EntityGraph(attributePaths = {"appointment", "appointment.pet", "appointment.service", "appointment.doctor", "appointment.doctor.user"})
    List<MedicalRecord> findByAppointment_Customer_IdOrderByCreatedAtDesc(Long customerId);

    @EntityGraph(attributePaths = {"appointment", "appointment.pet", "appointment.customer", "appointment.service"})
    List<MedicalRecord> findByAppointment_Doctor_IdOrderByCreatedAtDesc(Long doctorId);

    @EntityGraph(attributePaths = {"appointment", "appointment.service", "appointment.doctor", "appointment.doctor.user"})
    List<MedicalRecord> findByAppointment_Pet_IdOrderByCreatedAtDesc(Long petId);

    @EntityGraph(attributePaths = {"appointment", "appointment.pet", "appointment.customer", "appointment.service", "appointment.doctor", "appointment.doctor.user"})
    List<MedicalRecord> findAllByOrderByCreatedAtDesc();
}

