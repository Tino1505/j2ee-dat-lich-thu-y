package com.cuncung.repository;

import com.cuncung.entity.Product;
import com.cuncung.entity.enums.ProductType;
import com.cuncung.entity.enums.Species;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Repository truy vấn bảng products (hàng hóa GOODS và thú cưng đang bán PET).
 * Chứa các câu UPDATE nguyên tử (atomic) để trừ/cộng tồn kho an toàn khi đặt/hủy đơn.
 */
public interface ProductRepository extends JpaRepository<Product, Long> {

    @EntityGraph(attributePaths = {"category", "petDetail"})
    Optional<Product> findBySlugAndVisibleTrue(String slug);

    @EntityGraph(attributePaths = {"category", "petDetail"})
    Optional<Product> findWithDetailsById(Long id);

    boolean existsBySkuIgnoreCase(String sku);

    boolean existsBySkuIgnoreCaseAndIdNot(String sku, Long id);

    boolean existsBySlugIgnoreCase(String slug);

    long countByCategory_Id(Long categoryId);

    @EntityGraph(attributePaths = {"category", "petDetail"})
    List<Product> findTop8ByProductTypeAndVisibleTrueOrderByCreatedAtDesc(ProductType productType);

    @EntityGraph(attributePaths = {"category", "petDetail"})
    List<Product> findByProductTypeOrderByCreatedAtDesc(ProductType productType);

    @EntityGraph(attributePaths = {"category", "petDetail"})
    List<Product> findByNameContainingIgnoreCase(String name);

    @EntityGraph(attributePaths = {"category", "petDetail"})
    @Query(
            value = """
                    SELECT p FROM Product p
                    LEFT JOIN p.petDetail pd
                    WHERE p.productType = :productType
                      AND (:categoryId IS NULL OR p.category.id = :categoryId)
                      AND (:species IS NULL OR pd.species = :species)
                      AND (:visible IS NULL OR p.visible = :visible)
                      AND (:stockStatus IS NULL OR :stockStatus = ''
                           OR (:stockStatus = 'IN_STOCK' AND p.stockQuantity > 0)
                           OR (:stockStatus = 'OUT_OF_STOCK' AND p.stockQuantity = 0))
                      AND (:keyword IS NULL OR :keyword = ''
                           OR LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
                           OR LOWER(p.sku) LIKE LOWER(CONCAT('%', :keyword, '%'))
                           OR LOWER(COALESCE(pd.breed, '')) LIKE LOWER(CONCAT('%', :keyword, '%')))
                    """,
            countQuery = """
                    SELECT COUNT(p.id) FROM Product p
                    LEFT JOIN p.petDetail pd
                    WHERE p.productType = :productType
                      AND (:categoryId IS NULL OR p.category.id = :categoryId)
                      AND (:species IS NULL OR pd.species = :species)
                      AND (:visible IS NULL OR p.visible = :visible)
                      AND (:stockStatus IS NULL OR :stockStatus = ''
                           OR (:stockStatus = 'IN_STOCK' AND p.stockQuantity > 0)
                           OR (:stockStatus = 'OUT_OF_STOCK' AND p.stockQuantity = 0))
                      AND (:keyword IS NULL OR :keyword = ''
                           OR LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
                           OR LOWER(p.sku) LIKE LOWER(CONCAT('%', :keyword, '%'))
                           OR LOWER(COALESCE(pd.breed, '')) LIKE LOWER(CONCAT('%', :keyword, '%')))
                    """)
    Page<Product> searchAdminPetListings(
            @Param("productType") ProductType productType,
            @Param("categoryId") Long categoryId,
            @Param("species") Species species,
            @Param("visible") Boolean visible,
            @Param("stockStatus") String stockStatus,
            @Param("keyword") String keyword,
            Pageable pageable);

    @EntityGraph(attributePaths = {"category", "petDetail"})
    @Query(
            value = """
                    SELECT p FROM Product p
                    WHERE p.productType = :productType
                      AND p.visible = true
                      AND (:categoryId IS NULL OR p.category.id = :categoryId)
                      AND (:keyword IS NULL OR :keyword = ''
                           OR LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
                           OR LOWER(COALESCE(p.brand, '')) LIKE LOWER(CONCAT('%', :keyword, '%')))
                      AND (:minPrice IS NULL OR p.price >= :minPrice)
                      AND (:maxPrice IS NULL OR p.price <= :maxPrice)
                    """,
            countQuery = """
                    SELECT COUNT(p.id) FROM Product p
                    WHERE p.productType = :productType
                      AND p.visible = true
                      AND (:categoryId IS NULL OR p.category.id = :categoryId)
                      AND (:keyword IS NULL OR :keyword = ''
                           OR LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
                           OR LOWER(COALESCE(p.brand, '')) LIKE LOWER(CONCAT('%', :keyword, '%')))
                      AND (:minPrice IS NULL OR p.price >= :minPrice)
                      AND (:maxPrice IS NULL OR p.price <= :maxPrice)
                    """)
    Page<Product> searchVisibleProducts(
            @Param("productType") ProductType productType,
            @Param("categoryId") Long categoryId,
            @Param("keyword") String keyword,
            @Param("minPrice") BigDecimal minPrice,
            @Param("maxPrice") BigDecimal maxPrice,
            Pageable pageable);

    @EntityGraph(attributePaths = {"category"})
    List<Product> findByStockQuantityLessThanEqualOrderByStockQuantityAsc(Integer threshold);

    /**
     * Trừ kho nguyên tử: chỉ trừ nếu stock_quantity >= qty.
     * Trả về 1 nếu trừ thành công, 0 nếu hết hàng / không đủ tồn kho.
     */
    @Modifying
    @Query("""
            UPDATE Product p
            SET p.stockQuantity = p.stockQuantity - :qty
            WHERE p.id = :productId
              AND p.visible = true
              AND p.stockQuantity >= :qty
            """)
    int decreaseStockIfAvailable(@Param("productId") Long productId, @Param("qty") int qty);

    /**
     * Hoàn kho nguyên tử khi hủy đơn hàng.
     */
    @Modifying
    @Query("""
            UPDATE Product p
            SET p.stockQuantity = p.stockQuantity + :qty
            WHERE p.id = :productId
            """)
    int increaseStock(@Param("productId") Long productId, @Param("qty") int qty);
}

