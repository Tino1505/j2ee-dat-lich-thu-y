package com.cuncung.repository;

import com.cuncung.entity.ProductPetDetail;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository truy vấn bảng product_pet_details.
 */
public interface ProductPetDetailRepository extends JpaRepository<ProductPetDetail, Long> {

    Optional<ProductPetDetail> findByProduct_Id(Long productId);
}

