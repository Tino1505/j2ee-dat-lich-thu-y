package com.cuncung.repository;

import com.cuncung.entity.OrderItem;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository truy vấn bảng order_items.
 */
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    List<OrderItem> findByOrder_Id(Long orderId);

    long countByProduct_Id(Long productId);
}

