package com.cuncung.repository;

import com.cuncung.entity.Appointment;
import com.cuncung.entity.enums.AppointmentStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Repository truy vấn bảng appointments.
 * Chứa các câu truy vấn kiểm tra trùng khoảng thời gian:
 *   ExistingStart < NewEnd AND ExistingEnd > NewStart
 */
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    Optional<Appointment> findByCode(String code);

    @EntityGraph(attributePaths = {"customer", "pet", "service", "doctor", "doctor.user", "resource", "medicalRecord"})
    Optional<Appointment> findWithDetailsById(Long id);

    @EntityGraph(attributePaths = {"pet", "service", "doctor", "doctor.user", "resource", "medicalRecord"})
    List<Appointment> findByCustomer_IdOrderByStartAtDesc(Long customerId);

    @EntityGraph(attributePaths = {"customer", "pet", "service", "medicalRecord"})
    List<Appointment> findByDoctor_IdAndStartAtBetweenOrderByStartAtAsc(
            Long doctorId, LocalDateTime startAt, LocalDateTime endAt);

    @EntityGraph(attributePaths = {"customer", "pet", "service", "medicalRecord"})
    List<Appointment> findByDoctor_IdOrderByStartAtDesc(Long doctorId);

    @EntityGraph(attributePaths = {"customer", "pet", "service", "doctor", "doctor.user", "resource", "medicalRecord"})
    List<Appointment> findAllByOrderByStartAtDesc();

    @Query("""
            SELECT COUNT(a) > 0 FROM Appointment a
            WHERE a.doctor.id = :doctorId
              AND a.status IN :activeStatuses
              AND a.startAt < :endAt
              AND a.endAt > :startAt
              AND (:excludeId IS NULL OR a.id <> :excludeId)
            """)
    boolean existsOverlappingDoctorAppointment(
            @Param("doctorId") Long doctorId,
            @Param("startAt") LocalDateTime startAt,
            @Param("endAt") LocalDateTime endAt,
            @Param("activeStatuses") Collection<AppointmentStatus> activeStatuses,
            @Param("excludeId") Long excludeId);

    @Query("""
            SELECT COUNT(a) FROM Appointment a
            WHERE a.resource.id = :resourceId
              AND a.status IN :activeStatuses
              AND a.startAt < :endAt
              AND a.endAt > :startAt
              AND (:excludeId IS NULL OR a.id <> :excludeId)
            """)
    long countOverlappingResourceAppointments(
            @Param("resourceId") Long resourceId,
            @Param("startAt") LocalDateTime startAt,
            @Param("endAt") LocalDateTime endAt,
            @Param("activeStatuses") Collection<AppointmentStatus> activeStatuses,
            @Param("excludeId") Long excludeId);

    @Query("""
            SELECT COUNT(a) > 0 FROM Appointment a
            WHERE a.pet.id = :petId
              AND a.status IN :activeStatuses
              AND a.startAt < :endAt
              AND a.endAt > :startAt
              AND (:excludeId IS NULL OR a.id <> :excludeId)
            """)
    boolean existsOverlappingPetAppointment(
            @Param("petId") Long petId,
            @Param("startAt") LocalDateTime startAt,
            @Param("endAt") LocalDateTime endAt,
            @Param("activeStatuses") Collection<AppointmentStatus> activeStatuses,
            @Param("excludeId") Long excludeId);

    @Query("""
            SELECT a FROM Appointment a
            WHERE a.doctor.id = :doctorId
              AND a.status IN :activeStatuses
              AND a.startAt < :rangeEnd
              AND a.endAt > :rangeStart
            ORDER BY a.startAt ASC
            """)
    List<Appointment> findActiveByDoctorAndRange(
            @Param("doctorId") Long doctorId,
            @Param("rangeStart") LocalDateTime rangeStart,
            @Param("rangeEnd") LocalDateTime rangeEnd,
            @Param("activeStatuses") Collection<AppointmentStatus> activeStatuses);

    @Query("""
            SELECT a FROM Appointment a
            WHERE a.resource.id = :resourceId
              AND a.status IN :activeStatuses
              AND a.startAt < :rangeEnd
              AND a.endAt > :rangeStart
            ORDER BY a.startAt ASC
            """)
    List<Appointment> findActiveByResourceAndRange(
            @Param("resourceId") Long resourceId,
            @Param("rangeStart") LocalDateTime rangeStart,
            @Param("rangeEnd") LocalDateTime rangeEnd,
            @Param("activeStatuses") Collection<AppointmentStatus> activeStatuses);

    @Query("""
            SELECT COALESCE(SUM(a.price), 0) FROM Appointment a
            WHERE a.status = com.cuncung.entity.enums.AppointmentStatus.COMPLETED
              AND a.startAt >= :fromDate
              AND a.startAt < :toDate
            """)
    BigDecimal sumCompletedRevenueBetween(
            @Param("fromDate") LocalDateTime fromDate,
            @Param("toDate") LocalDateTime toDate);
}

