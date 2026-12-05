package com.cuncung.repository;

import com.cuncung.entity.DoctorProfile;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Repository truy vấn bảng doctor_profiles.
 * Có phương thức khóa bi quan (PESSIMISTIC_WRITE -> UPDLOCK, ROWLOCK trên SQL Server)
 * để tuần tự hóa thao tác đặt lịch khám cho cùng một bác sĩ.
 */
public interface DoctorProfileRepository extends JpaRepository<DoctorProfile, Long> {

    @EntityGraph(attributePaths = {"user"})
    Optional<DoctorProfile> findWithUserById(Long id);

    @EntityGraph(attributePaths = {"user"})
    Optional<DoctorProfile> findByUser_Id(Long userId);

    boolean existsByLicenseNumberIgnoreCase(String licenseNumber);

    boolean existsByLicenseNumberIgnoreCaseAndIdNot(String licenseNumber, Long id);

    @EntityGraph(attributePaths = {"user"})
    List<DoctorProfile> findByAcceptingAppointmentsTrueAndUser_EnabledTrueOrderByIdAsc();

    @EntityGraph(attributePaths = {"user"})
    List<DoctorProfile> findAllByOrderByIdAsc();

    @Query("""
            SELECT DISTINCT d.specialization FROM DoctorProfile d
            WHERE d.specialization IS NOT NULL AND d.specialization <> ''
            ORDER BY d.specialization ASC
            """)
    List<String> findDistinctSpecializations();

    @EntityGraph(attributePaths = {"user"})
    @Query(
            value = """
                    SELECT d FROM DoctorProfile d
                    JOIN d.user u
                    WHERE (:accepting IS NULL OR d.acceptingAppointments = :accepting)
                      AND (:specialization IS NULL OR :specialization = '' OR d.specialization = :specialization)
                      AND (:keyword IS NULL OR :keyword = ''
                           OR LOWER(COALESCE(u.fullName, '')) LIKE LOWER(CONCAT('%', :keyword, '%'))
                           OR LOWER(u.email) LIKE LOWER(CONCAT('%', :keyword, '%'))
                           OR COALESCE(u.phone, '') LIKE CONCAT('%', :keyword, '%')
                           OR LOWER(d.licenseNumber) LIKE LOWER(CONCAT('%', :keyword, '%'))
                           OR LOWER(d.specialization) LIKE LOWER(CONCAT('%', :keyword, '%')))
                    """,
            countQuery = """
                    SELECT COUNT(d) FROM DoctorProfile d
                    JOIN d.user u
                    WHERE (:accepting IS NULL OR d.acceptingAppointments = :accepting)
                      AND (:specialization IS NULL OR :specialization = '' OR d.specialization = :specialization)
                      AND (:keyword IS NULL OR :keyword = ''
                           OR LOWER(COALESCE(u.fullName, '')) LIKE LOWER(CONCAT('%', :keyword, '%'))
                           OR LOWER(u.email) LIKE LOWER(CONCAT('%', :keyword, '%'))
                           OR COALESCE(u.phone, '') LIKE CONCAT('%', :keyword, '%')
                           OR LOWER(d.licenseNumber) LIKE LOWER(CONCAT('%', :keyword, '%'))
                           OR LOWER(d.specialization) LIKE LOWER(CONCAT('%', :keyword, '%')))
                    """
    )
    Page<DoctorProfile> searchDoctors(
            @Param("keyword") String keyword,
            @Param("specialization") String specialization,
            @Param("accepting") Boolean accepting,
            Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT d FROM DoctorProfile d JOIN FETCH d.user WHERE d.id = :id")
    Optional<DoctorProfile> findByIdForUpdate(@Param("id") Long id);
}

