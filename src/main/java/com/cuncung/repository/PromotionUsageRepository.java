package com.cuncung.repository;

import com.cuncung.entity.PromotionUsage;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository truy vấn bảng promotion_usages.
 */
public interface PromotionUsageRepository extends JpaRepository<PromotionUsage, Long> {

    long countByPromotion_IdAndUser_Id(Long promotionId, Long userId);

    Optional<PromotionUsage> findByOrder_Id(Long orderId);
}

