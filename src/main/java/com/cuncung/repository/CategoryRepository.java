package com.cuncung.repository;

import com.cuncung.entity.Category;
import com.cuncung.entity.enums.ProductType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository truy vấn bảng categories.
 */
public interface CategoryRepository extends JpaRepository<Category, Long> {

    Optional<Category> findBySlug(String slug);

    boolean existsByNameIgnoreCase(String name);

    boolean existsBySlugIgnoreCase(String slug);

    List<Category> findByProductTypeAndActiveTrueOrderByNameAsc(ProductType productType);

    List<Category> findByActiveTrueOrderByProductTypeAscNameAsc();
}

