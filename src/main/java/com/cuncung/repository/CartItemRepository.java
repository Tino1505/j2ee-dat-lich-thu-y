package com.cuncung.repository;

import com.cuncung.entity.CartItem;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository truy vấn bảng cart_items.
 */
public interface CartItemRepository extends JpaRepository<CartItem, Long> {

    Optional<CartItem> findByCart_IdAndProduct_Id(Long cartId, Long productId);

    void deleteByCart_Id(Long cartId);

    void deleteByProduct_Id(Long productId);
}

