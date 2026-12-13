package com.cuncung.scheduling.infrastructure.persistence;

import com.cuncung.scheduling.domain.ServiceItem;
import com.cuncung.scheduling.domain.ServiceType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ServiceItemRepository extends JpaRepository<ServiceItem, Long> {

  Optional<ServiceItem> findByCodeIgnoreCase(String code);

  boolean existsByCodeIgnoreCase(String code);

  @EntityGraph(attributePaths = {"resource"})
  Optional<ServiceItem> findWithResourceById(Long id);

  @EntityGraph(attributePaths = {"resource"})
  List<ServiceItem> findByActiveTrueOrderByServiceTypeAscPriceAsc();

  @EntityGraph(attributePaths = {"resource"})
  List<ServiceItem> findByServiceTypeAndActiveTrueOrderByPriceAsc(ServiceType serviceType);

  @EntityGraph(attributePaths = {"resource"})
  List<ServiceItem> findAllByOrderByServiceTypeAscNameAsc();
}
