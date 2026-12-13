package com.cuncung.scheduling.infrastructure.persistence;

import com.cuncung.scheduling.domain.Appointment;
import com.cuncung.scheduling.domain.AppointmentStatus;
import com.cuncung.scheduling.domain.ServiceType;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
  @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
  @Query("SELECT e FROM Appointment e WHERE e.id = :id")
  Optional<Appointment> findByIdForUpdate(@Param("id") Long id);

  @EntityGraph(
      attributePaths = {
        "customer",
        "pet",
        "service",
        "doctor",
        "doctor.user",
        "resource",
        "medicalRecord"
      })
  List<Appointment> findByStartAtGreaterThanEqualAndStartAtLessThanOrderByStartAtAsc(
      java.time.LocalDateTime start, java.time.LocalDateTime end);

  Optional<Appointment> findByCode(String code);

  @EntityGraph(
      attributePaths = {
        "customer",
        "pet",
        "service",
        "doctor",
        "doctor.user",
        "resource",
        "medicalRecord"
      })
  Optional<Appointment> findWithDetailsById(Long id);

  @EntityGraph(
      attributePaths = {"pet", "service", "doctor", "doctor.user", "resource", "medicalRecord"})
  List<Appointment> findByCustomer_IdOrderByStartAtDesc(Long customerId);

  @EntityGraph(attributePaths = {"customer", "pet", "service", "medicalRecord"})
  List<Appointment> findByDoctor_IdAndStartAtBetweenOrderByStartAtAsc(
      Long doctorId, LocalDateTime startAt, LocalDateTime endAt);

  @EntityGraph(attributePaths = {"customer", "pet", "service", "medicalRecord"})
  List<Appointment> findByDoctor_IdOrderByStartAtDesc(Long doctorId);

  @EntityGraph(
      attributePaths = {
        "customer",
        "pet",
        "service",
        "doctor",
        "doctor.user",
        "resource",
        "medicalRecord"
      })
  List<Appointment> findAllByOrderByStartAtDesc();

  @Query(
      """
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

  @Query(
      """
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

  @Query(
      """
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

  @Query(
      """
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

  @Query(
      """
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

  @Query(
      """
            SELECT COALESCE(SUM(a.price), 0) FROM Appointment a
            WHERE a.status = com.cuncung.scheduling.domain.AppointmentStatus.COMPLETED
              AND a.paidAt >= :fromDate
              AND a.paidAt < :toDate
            """)
  BigDecimal sumCompletedRevenueBetween(
      @Param("fromDate") LocalDateTime fromDate, @Param("toDate") LocalDateTime toDate);

  @EntityGraph(
      attributePaths = {"pet", "service", "doctor", "doctor.user", "resource", "medicalRecord"})
  @Query(
      """
            SELECT a FROM Appointment a
            JOIN a.pet p
            JOIN a.service s
            LEFT JOIN a.doctor d
            LEFT JOIN d.user du
            WHERE a.customer.id = :customerId
              AND (:filterByStatus = false OR a.status IN :statuses)
              AND (:keyword IS NULL
                   OR LOWER(a.code) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(s.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR (du.fullName IS NOT NULL AND LOWER(du.fullName) LIKE LOWER(CONCAT('%', :keyword, '%'))))
            """)
  Page<Appointment> searchCustomerAppointments(
      @Param("customerId") Long customerId,
      @Param("filterByStatus") boolean filterByStatus,
      @Param("statuses") Collection<AppointmentStatus> statuses,
      @Param("keyword") String keyword,
      Pageable pageable);

  long countByCustomer_Id(Long customerId);

  long countByCustomer_IdAndStatusIn(Long customerId, Collection<AppointmentStatus> statuses);

  @EntityGraph(attributePaths = {"customer", "pet", "service", "medicalRecord"})
  @Query(
      """
            SELECT a FROM Appointment a
            JOIN a.customer c
            JOIN a.pet p
            WHERE a.doctor.id = :doctorId
              AND (:status IS NULL OR a.status = :status)
              AND (:fromDateTime IS NULL OR a.startAt >= :fromDateTime)
              AND (:toDateTime IS NULL OR a.startAt < :toDateTime)
              AND (:keyword IS NULL
                   OR LOWER(a.code) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR (c.fullName IS NOT NULL AND LOWER(c.fullName) LIKE LOWER(CONCAT('%', :keyword, '%')))
                   OR (c.phone IS NOT NULL AND LOWER(c.phone) LIKE LOWER(CONCAT('%', :keyword, '%')))
                   OR LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%')))
            """)
  Page<Appointment> searchDoctorAppointments(
      @Param("doctorId") Long doctorId,
      @Param("status") AppointmentStatus status,
      @Param("fromDateTime") LocalDateTime fromDateTime,
      @Param("toDateTime") LocalDateTime toDateTime,
      @Param("keyword") String keyword,
      Pageable pageable);

  long countByDoctor_Id(Long doctorId);

  long countByDoctor_IdAndStatus(Long doctorId, AppointmentStatus status);

  long countByDoctor_IdAndStartAtGreaterThanEqualAndStartAtLessThan(
      Long doctorId, LocalDateTime dayStart, LocalDateTime dayEnd);

  @EntityGraph(
      attributePaths = {
        "customer",
        "pet",
        "service",
        "doctor",
        "doctor.user",
        "resource",
        "medicalRecord"
      })
  @Query(
      """
            SELECT a FROM Appointment a
            JOIN a.customer c
            JOIN a.pet p
            JOIN a.service s
            LEFT JOIN a.doctor d
            WHERE (:status IS NULL OR a.status = :status)
              AND (:serviceType IS NULL OR s.serviceType = :serviceType)
              AND (:doctorId IS NULL OR d.id = :doctorId)
              AND (:dayStart IS NULL OR (a.startAt >= :dayStart AND a.startAt < :dayEnd))
              AND (:keyword IS NULL
                   OR LOWER(a.code) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR (c.fullName IS NOT NULL AND LOWER(c.fullName) LIKE LOWER(CONCAT('%', :keyword, '%')))
                   OR (c.phone IS NOT NULL AND LOWER(c.phone) LIKE LOWER(CONCAT('%', :keyword, '%')))
                   OR LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%')))
            """)
  Page<Appointment> searchAdminAppointments(
      @Param("status") AppointmentStatus status,
      @Param("serviceType") ServiceType serviceType,
      @Param("doctorId") Long doctorId,
      @Param("dayStart") LocalDateTime dayStart,
      @Param("dayEnd") LocalDateTime dayEnd,
      @Param("keyword") String keyword,
      Pageable pageable);

  long countByService_ServiceType(ServiceType serviceType);

  long countByStatus(AppointmentStatus status);
}
