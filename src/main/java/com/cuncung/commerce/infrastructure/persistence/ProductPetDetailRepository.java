package com.cuncung.commerce.infrastructure.persistence;

import com.cuncung.commerce.domain.ProductPetDetail;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductPetDetailRepository extends JpaRepository<ProductPetDetail, Long> {

  Optional<ProductPetDetail> findByProduct_Id(Long productId);
}
