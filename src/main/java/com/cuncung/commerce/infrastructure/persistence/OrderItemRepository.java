package com.cuncung.commerce.infrastructure.persistence;

import com.cuncung.commerce.domain.OrderItem;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

  List<OrderItem> findByOrder_Id(Long orderId);

  long countByProduct_Id(Long productId);
}
