package com.cuncung.clinical.infrastructure.persistence;

import com.cuncung.clinical.domain.MedicalRecord;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MedicalRecordRepository extends JpaRepository<MedicalRecord, Long> {

  @EntityGraph(
      attributePaths = {
        "appointment",
        "appointment.pet",
        "appointment.customer",
        "appointment.doctor"
      })
  List<MedicalRecord> findByFinalizedTrueAndFollowUpDateBetweenOrderByFollowUpDateAsc(
      java.time.LocalDate from, java.time.LocalDate to);

  @EntityGraph(
      attributePaths = {
        "appointment",
        "appointment.pet",
        "appointment.customer",
        "appointment.service",
        "appointment.doctor",
        "appointment.doctor.user"
      })
  Optional<MedicalRecord> findWithDetailsById(Long id);

  @EntityGraph(
      attributePaths = {
        "appointment",
        "appointment.pet",
        "appointment.customer",
        "appointment.service",
        "appointment.doctor",
        "appointment.doctor.user"
      })
  Optional<MedicalRecord> findByAppointment_Id(Long appointmentId);

  @EntityGraph(
      attributePaths = {
        "appointment",
        "appointment.pet",
        "appointment.service",
        "appointment.doctor",
        "appointment.doctor.user"
      })
  List<MedicalRecord> findByAppointment_Customer_IdOrderByCreatedAtDesc(Long customerId);

  @EntityGraph(
      attributePaths = {
        "appointment",
        "appointment.pet",
        "appointment.customer",
        "appointment.service"
      })
  List<MedicalRecord> findByAppointment_Doctor_IdOrderByCreatedAtDesc(Long doctorId);

  @EntityGraph(
      attributePaths = {
        "appointment",
        "appointment.service",
        "appointment.doctor",
        "appointment.doctor.user"
      })
  List<MedicalRecord> findByAppointment_Pet_IdOrderByCreatedAtDesc(Long petId);

  @EntityGraph(
      attributePaths = {
        "appointment",
        "appointment.pet",
        "appointment.customer",
        "appointment.service",
        "appointment.doctor",
        "appointment.doctor.user"
      })
  List<MedicalRecord> findAllByOrderByCreatedAtDesc();

  @EntityGraph(
      attributePaths = {
        "appointment",
        "appointment.pet",
        "appointment.customer",
        "appointment.service",
        "appointment.doctor",
        "appointment.doctor.user"
      })
  @Query(
      """
            SELECT r FROM MedicalRecord r
            JOIN r.appointment a
            JOIN a.pet p
            JOIN a.customer c
            WHERE (:keyword IS NULL
                   OR LOWER(r.code) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(a.code) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR (c.fullName IS NOT NULL AND LOWER(c.fullName) LIKE LOWER(CONCAT('%', :keyword, '%')))
                   OR LOWER(r.diagnosis) LIKE LOWER(CONCAT('%', :keyword, '%')))
            """)
  Page<MedicalRecord> searchAdminMedicalRecords(
      @Param("keyword") String keyword, Pageable pageable);
}
