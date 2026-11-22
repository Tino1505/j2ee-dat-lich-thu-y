package com.cuncung.repository;

import com.cuncung.entity.Order;
import com.cuncung.entity.enums.OrderStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Repository truy vấn bảng orders.
 */
public interface OrderRepository extends JpaRepository<Order, Long> {

    Optional<Order> findByCode(String code);

    @EntityGraph(attributePaths = {"customer", "promotion", "items", "items.product", "items.product.petDetail"})
    Optional<Order> findWithDetailsById(Long id);

    @EntityGraph(attributePaths = {"items", "promotion"})
    List<Order> findByCustomer_IdOrderByCreatedAtDesc(Long customerId);

    @EntityGraph(attributePaths = {"customer", "promotion", "items"})
    List<Order> findAllByOrderByCreatedAtDesc();

    @EntityGraph(attributePaths = {"customer", "promotion"})
    List<Order> findByStatusOrderByCreatedAtDesc(OrderStatus status);

    @Query("""
            SELECT COALESCE(SUM(o.totalAmount), 0) FROM Order o
            WHERE (o.status = com.cuncung.entity.enums.OrderStatus.DELIVERED
                   AND o.deliveredAt >= :fromDate AND o.deliveredAt < :toDate)
               OR (o.status = com.cuncung.entity.enums.OrderStatus.COMPLETED
                   AND o.completedAt >= :fromDate AND o.completedAt < :toDate)
            """)
    BigDecimal sumCompletedOrderRevenueBetween(
            @Param("fromDate") LocalDateTime fromDate,
            @Param("toDate") LocalDateTime toDate);
}

