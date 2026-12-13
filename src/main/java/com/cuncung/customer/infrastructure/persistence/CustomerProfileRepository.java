package com.cuncung.customer.infrastructure.persistence;

import com.cuncung.customer.domain.CustomerProfile;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerProfileRepository extends JpaRepository<CustomerProfile, Long> {

  Optional<CustomerProfile> findByUser_Id(Long userId);
}
