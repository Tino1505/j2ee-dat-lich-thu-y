package com.cuncung.repository;

import com.cuncung.entity.Order;
import com.cuncung.entity.enums.FulfillmentMethod;
import com.cuncung.entity.enums.OrderStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Repository truy vấn bảng orders.
 */
public interface OrderRepository extends JpaRepository<Order, Long> {

    interface AdminOrderKpiProjection {
        long getTotalCount();
        Long getInStoreCount();
        Long getDeliveryCount();
        BigDecimal getTotalRevenue();
    }

    Optional<Order> findByCode(String code);

    @EntityGraph(attributePaths = {"customer", "promotion", "items", "items.product", "items.product.petDetail"})
    Optional<Order> findWithDetailsById(Long id);

    @EntityGraph(attributePaths = {"items", "promotion"})
    List<Order> findByCustomer_IdOrderByCreatedAtDesc(Long customerId);

    @EntityGraph(attributePaths = {"customer", "promotion", "items"})
    List<Order> findAllByOrderByCreatedAtDesc();

    /**
     * Bước 1 (Two-Step Pagination): Phân trang trực tiếp theo ID trên SQL Server kèm countQuery tường minh
     * để tránh cảnh báo Hibernate HHH90003004 khi Order có quan hệ @OneToMany items.
     */
    @Query(
            value = """
                    SELECT o.id FROM Order o
                    WHERE (:fromDateTime IS NULL OR o.createdAt >= :fromDateTime)
                      AND (:toDateTime IS NULL OR o.createdAt < :toDateTime)
                      AND (:method IS NULL OR o.fulfillmentMethod = :method)
                      AND (:filterByStatus = false OR o.status IN :statuses)
                      AND (:keyword IS NULL OR :keyword = ''
                           OR LOWER(o.code) LIKE LOWER(CONCAT('%', :keyword, '%'))
                           OR LOWER(o.receiverName) LIKE LOWER(CONCAT('%', :keyword, '%'))
                           OR LOWER(o.receiverPhone) LIKE LOWER(CONCAT('%', :keyword, '%'))
                           OR (:shortCodeSuffix IS NOT NULL AND o.fulfillmentMethod = :shortCodeMethod
                               AND LOWER(o.code) LIKE LOWER(CONCAT('%', :shortCodeSuffix, '%'))))
                    """,
            countQuery = """
                    SELECT COUNT(o.id) FROM Order o
                    WHERE (:fromDateTime IS NULL OR o.createdAt >= :fromDateTime)
                      AND (:toDateTime IS NULL OR o.createdAt < :toDateTime)
                      AND (:method IS NULL OR o.fulfillmentMethod = :method)
                      AND (:filterByStatus = false OR o.status IN :statuses)
                      AND (:keyword IS NULL OR :keyword = ''
                           OR LOWER(o.code) LIKE LOWER(CONCAT('%', :keyword, '%'))
                           OR LOWER(o.receiverName) LIKE LOWER(CONCAT('%', :keyword, '%'))
                           OR LOWER(o.receiverPhone) LIKE LOWER(CONCAT('%', :keyword, '%'))
                           OR (:shortCodeSuffix IS NOT NULL AND o.fulfillmentMethod = :shortCodeMethod
                               AND LOWER(o.code) LIKE LOWER(CONCAT('%', :shortCodeSuffix, '%'))))
                    """)
    Page<Long> findAdminOrderIds(
            @Param("fromDateTime") LocalDateTime fromDateTime,
            @Param("toDateTime") LocalDateTime toDateTime,
            @Param("method") FulfillmentMethod method,
            @Param("filterByStatus") boolean filterByStatus,
            @Param("statuses") Collection<OrderStatus> statuses,
            @Param("keyword") String keyword,
            @Param("shortCodeMethod") FulfillmentMethod shortCodeMethod,
            @Param("shortCodeSuffix") String shortCodeSuffix,
            Pageable pageable);

    /**
     * Bước 2 (Two-Step Pagination): Batch-fetch chi tiết cho đúng các đơn thuộc trang hiện tại (không N+1).
     */
    @EntityGraph(attributePaths = {"customer", "promotion", "items"})
    List<Order> findWithDetailsByIdIn(Collection<Long> ids);

    /**
     * Tổng hợp 4 thẻ KPI trực tiếp tại tầng Database theo bộ lọc đang áp dụng.
     */
    @Query("""
            SELECT COUNT(o.id) AS totalCount,
                   COALESCE(SUM(CASE WHEN o.fulfillmentMethod = com.cuncung.entity.enums.FulfillmentMethod.IN_STORE THEN 1L ELSE 0L END), 0L) AS inStoreCount,
                   COALESCE(SUM(CASE WHEN o.fulfillmentMethod = com.cuncung.entity.enums.FulfillmentMethod.DELIVERY THEN 1L ELSE 0L END), 0L) AS deliveryCount,
                   COALESCE(SUM(CASE WHEN o.status <> com.cuncung.entity.enums.OrderStatus.CANCELLED THEN o.totalAmount ELSE 0 END), 0) AS totalRevenue
            FROM Order o
            WHERE (:fromDateTime IS NULL OR o.createdAt >= :fromDateTime)
              AND (:toDateTime IS NULL OR o.createdAt < :toDateTime)
              AND (:method IS NULL OR o.fulfillmentMethod = :method)
              AND (:filterByStatus = false OR o.status IN :statuses)
              AND (:keyword IS NULL OR :keyword = ''
                   OR LOWER(o.code) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(o.receiverName) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(o.receiverPhone) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR (:shortCodeSuffix IS NOT NULL AND o.fulfillmentMethod = :shortCodeMethod
                       AND LOWER(o.code) LIKE LOWER(CONCAT('%', :shortCodeSuffix, '%'))))
            """)
    AdminOrderKpiProjection summarizeAdminOrderKpis(
            @Param("fromDateTime") LocalDateTime fromDateTime,
            @Param("toDateTime") LocalDateTime toDateTime,
            @Param("method") FulfillmentMethod method,
            @Param("filterByStatus") boolean filterByStatus,
            @Param("statuses") Collection<OrderStatus> statuses,
            @Param("keyword") String keyword,
            @Param("shortCodeMethod") FulfillmentMethod shortCodeMethod,
            @Param("shortCodeSuffix") String shortCodeSuffix);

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
