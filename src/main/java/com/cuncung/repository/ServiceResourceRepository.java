package com.cuncung.repository;

import com.cuncung.entity.ServiceResource;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Repository truy vấn bảng service_resources (khu vực grooming/spa).
 * Có khóa bi quan PESSIMISTIC_WRITE để chống vượt quá sức chứa (capacity) khi đặt lịch đồng thời.
 */
public interface ServiceResourceRepository extends JpaRepository<ServiceResource, Long> {

    Optional<ServiceResource> findByCode(String code);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM ServiceResource r WHERE r.id = :id")
    Optional<ServiceResource> findByIdForUpdate(@Param("id") Long id);
}

