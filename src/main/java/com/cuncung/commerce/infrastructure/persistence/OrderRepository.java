package com.cuncung.commerce.infrastructure.persistence;

import com.cuncung.commerce.domain.FulfillmentMethod;
import com.cuncung.commerce.domain.Order;
import com.cuncung.commerce.domain.OrderStatus;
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

public interface OrderRepository extends JpaRepository<Order, Long> {
  @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
  @Query("SELECT e FROM Order e WHERE e.id = :id")
  Optional<Order> findByIdForUpdate(@Param("id") Long id);

  interface AdminOrderKpiProjection {
    long getTotalCount();

    Long getInStoreCount();

    Long getDeliveryCount();

    BigDecimal getTotalRevenue();
  }

  Optional<Order> findByCode(String code);

  @EntityGraph(
      attributePaths = {
        "customer",
        "promotion",
        "items",
        "items.product",
        "items.product.petDetail"
      })
  Optional<Order> findWithDetailsById(Long id);

  @EntityGraph(attributePaths = {"items", "promotion"})
  List<Order> findByCustomer_IdOrderByCreatedAtDesc(Long customerId);

  @EntityGraph(attributePaths = {"customer", "promotion", "items"})
  List<Order> findAllByOrderByCreatedAtDesc();

  @Query(
      value =
          """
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
      countQuery =
          """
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

  @EntityGraph(attributePaths = {"customer", "promotion", "items"})
  List<Order> findWithDetailsByIdIn(Collection<Long> ids);

  @Query(
      """
            SELECT COUNT(o.id) AS totalCount,
                   COALESCE(SUM(CASE WHEN o.fulfillmentMethod = com.cuncung.commerce.domain.FulfillmentMethod.IN_STORE THEN 1L ELSE 0L END), 0L) AS inStoreCount,
                   COALESCE(SUM(CASE WHEN o.fulfillmentMethod = com.cuncung.commerce.domain.FulfillmentMethod.DELIVERY THEN 1L ELSE 0L END), 0L) AS deliveryCount,
                   COALESCE(SUM(CASE WHEN (o.status = com.cuncung.commerce.domain.OrderStatus.COMPLETED OR o.status = com.cuncung.commerce.domain.OrderStatus.DELIVERED) THEN o.totalAmount ELSE 0 END), 0) AS totalRevenue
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

  @Query(
      "SELECT COALESCE(SUM(o.totalAmount),0) FROM Order o WHERE o.paidAt >= :fromDate AND o.paidAt < :toDate")
  BigDecimal sumCompletedOrderRevenueBetween(
      @Param("fromDate") LocalDateTime fromDate, @Param("toDate") LocalDateTime toDate);

  @Query(
      "SELECT COALESCE(SUM(o.totalAmount),0) FROM Order o WHERE o.refundedAt >= :fromDate AND o.refundedAt < :toDate")
  BigDecimal sumRefundsBetween(
      @Param("fromDate") LocalDateTime fromDate, @Param("toDate") LocalDateTime toDate);
}
