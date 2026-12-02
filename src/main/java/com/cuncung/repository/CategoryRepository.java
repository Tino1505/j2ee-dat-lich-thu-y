package com.cuncung.repository;

import com.cuncung.entity.Category;
import com.cuncung.entity.enums.ProductType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Repository truy vấn bảng categories.
 */
public interface CategoryRepository extends JpaRepository<Category, Long> {

    Optional<Category> findBySlug(String slug);

    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);

    boolean existsBySlugIgnoreCase(String slug);

    List<Category> findByProductTypeAndActiveTrueOrderByNameAsc(ProductType productType);

    List<Category> findByActiveTrueOrderByProductTypeAscNameAsc();

    @Query(
            value = """
                    SELECT c FROM Category c
                    WHERE (:productType IS NULL OR c.productType = :productType)
                      AND (:keyword IS NULL OR :keyword = ''
                           OR LOWER(c.name) LIKE LOWER(CONCAT('%', :keyword, '%')))
                    """,
            countQuery = """
                    SELECT COUNT(c.id) FROM Category c
                    WHERE (:productType IS NULL OR c.productType = :productType)
                      AND (:keyword IS NULL OR :keyword = ''
                           OR LOWER(c.name) LIKE LOWER(CONCAT('%', :keyword, '%')))
                    """)
    Page<Category> searchCategories(
            @Param("productType") ProductType productType,
            @Param("keyword") String keyword,
            Pageable pageable);
}

