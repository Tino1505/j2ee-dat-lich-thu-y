package com.cuncung.repository;

import com.cuncung.entity.ServiceItem;
import com.cuncung.entity.enums.ServiceType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository truy vấn bảng services (danh mục dịch vụ khám bệnh và grooming).
 */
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

