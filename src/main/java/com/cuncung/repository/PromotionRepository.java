package com.cuncung.repository;

import com.cuncung.entity.Promotion;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Repository truy vấn bảng promotions.
 */
public interface PromotionRepository extends JpaRepository<Promotion, Long> {

    Optional<Promotion> findByCodeIgnoreCase(String code);

    boolean existsByCodeIgnoreCase(String code);

    @Query("""
            SELECT p FROM Promotion p
            WHERE p.active = true
              AND p.startAt <= :now
              AND p.endAt >= :now
              AND (p.usageLimit IS NULL OR p.usedCount < p.usageLimit)
            ORDER BY p.endAt ASC
            """)
    List<Promotion> findActivePromotions(@Param("now") LocalDateTime now);

    @Modifying
    @Query("""
            UPDATE Promotion p
            SET p.usedCount = p.usedCount + 1
            WHERE p.id = :id
              AND (p.usageLimit IS NULL OR p.usedCount < p.usageLimit)
            """)
    int incrementUsedCountIfAvailable(@Param("id") Long id);

    @Modifying
    @Query("""
            UPDATE Promotion p
            SET p.usedCount = CASE WHEN p.usedCount > 0 THEN p.usedCount - 1 ELSE 0 END
            WHERE p.id = :id
            """)
    int decrementUsedCount(@Param("id") Long id);
}

