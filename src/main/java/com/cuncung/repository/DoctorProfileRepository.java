package com.cuncung.repository;

import com.cuncung.entity.DoctorProfile;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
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

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT d FROM DoctorProfile d JOIN FETCH d.user WHERE d.id = :id")
    Optional<DoctorProfile> findByIdForUpdate(@Param("id") Long id);
}

