package com.cuncung.repository;

import com.cuncung.entity.Cart;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository truy vấn bảng carts.
 */
public interface CartRepository extends JpaRepository<Cart, Long> {

    @EntityGraph(attributePaths = {"items", "items.product", "items.product.category", "items.product.petDetail"})
    Optional<Cart> findByUser_Id(Long userId);
}

