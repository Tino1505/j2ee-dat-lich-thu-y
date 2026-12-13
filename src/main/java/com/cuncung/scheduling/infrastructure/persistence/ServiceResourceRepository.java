package com.cuncung.scheduling.infrastructure.persistence;

import com.cuncung.scheduling.domain.ServiceResource;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ServiceResourceRepository extends JpaRepository<ServiceResource, Long> {

  Optional<ServiceResource> findByCode(String code);

  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("SELECT r FROM ServiceResource r WHERE r.id = :id")
  Optional<ServiceResource> findByIdForUpdate(@Param("id") Long id);
}
