package com.cuncung.commerce.infrastructure.persistence;

import com.cuncung.commerce.domain.CartItem;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {

  Optional<CartItem> findByCart_IdAndProduct_Id(Long cartId, Long productId);

  void deleteByCart_Id(Long cartId);

  void deleteByProduct_Id(Long productId);
}
