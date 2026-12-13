package com.cuncung.commerce.infrastructure.persistence;

import com.cuncung.commerce.domain.PromotionUsage;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PromotionUsageRepository extends JpaRepository<PromotionUsage, Long> {

  long countByPromotion_IdAndUser_Id(Long promotionId, Long userId);

  Optional<PromotionUsage> findByOrder_Id(Long orderId);
}
