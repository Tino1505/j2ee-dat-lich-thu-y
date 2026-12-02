package com.cuncung.service;

import com.cuncung.entity.Product;
import com.cuncung.entity.enums.ProductType;
import com.cuncung.entity.enums.Species;
import com.cuncung.exception.ResourceNotFoundException;
import com.cuncung.repository.ProductRepository;
import java.math.BigDecimal;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service xử lý nghiệp vụ tìm kiếm, phân trang và truy vấn Sản phẩm (GOODS) & Thú cưng đang bán (PET).
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductService {

    private final ProductRepository productRepository;

    /**
     * Tìm kiếm & phân trang sản phẩm/thú cưng đang hiển thị cho khách hàng (/products, /pets).
     */
    public Page<Product> searchVisibleProducts(
            ProductType productType,
            Long categoryId,
            String keyword,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            int page,
            int pageSize) {

        String trimmedKeyword = normalizeBlankToNull(keyword);
        int safePage = Math.max(0, page);
        Sort sort = Sort.by(Sort.Direction.DESC, "createdAt").and(Sort.by(Sort.Direction.DESC, "id"));
        Pageable pageable = PageRequest.of(safePage, pageSize, sort);

        Page<Product> result = productRepository.searchVisibleProducts(
                productType, categoryId, trimmedKeyword, minPrice, maxPrice, pageable);
        if (result.getTotalPages() > 0 && safePage >= result.getTotalPages()) {
            result = productRepository.searchVisibleProducts(
                    productType, categoryId, trimmedKeyword, minPrice, maxPrice,
                    PageRequest.of(result.getTotalPages() - 1, pageSize, sort));
        }
        return result;
    }

    /**
     * Lấy chi tiết sản phẩm/thú cưng đang hiển thị theo slug và đúng loại.
     */
    public Product getVisibleProductBySlug(String slug, ProductType expectedType, String notFoundMessage) {
        return productRepository.findBySlugAndVisibleTrue(slug)
                .filter(p -> p.getProductType() == expectedType)
                .orElseThrow(() -> new ResourceNotFoundException(notFoundMessage));
    }

    /**
     * Tìm kiếm, sắp xếp & phân trang trực tiếp tại DB cho trang Admin Thú cưng đang bán (/admin/pet-listings).
     */
    public Page<Product> searchAdminPetListings(
            Long categoryId,
            Species species,
            Boolean visible,
            String stockStatus,
            String keyword,
            String sortBy,
            String sortDir,
            int page,
            int pageSize) {

        String trimmedKeyword = normalizeBlankToNull(keyword);
        String normalizedStockStatus = normalizeBlankToNull(stockStatus);
        Sort.Direction direction = "asc".equalsIgnoreCase(sortDir) ? Sort.Direction.ASC : Sort.Direction.DESC;
        String sortProperty = switch (sortBy != null ? sortBy : "createdAt") {
            case "name" -> "name";
            case "price" -> "price";
            case "stockQuantity" -> "stockQuantity";
            case "visible" -> "visible";
            default -> "createdAt";
        };
        Sort sort = Sort.by(direction, sortProperty).and(Sort.by(Sort.Direction.DESC, "id"));

        int safePage = Math.max(0, page);
        Page<Product> result = productRepository.searchAdminPetListings(
                ProductType.PET, categoryId, species, visible, normalizedStockStatus, trimmedKeyword,
                PageRequest.of(safePage, pageSize, sort));
        if (result.getTotalPages() > 0 && safePage >= result.getTotalPages()) {
            result = productRepository.searchAdminPetListings(
                    ProductType.PET, categoryId, species, visible, normalizedStockStatus, trimmedKeyword,
                    PageRequest.of(result.getTotalPages() - 1, pageSize, sort));
        }
        return result;
    }

    /**
     * Lấy danh sách sản phẩm hàng hóa (GOODS) cho trang Admin (/admin/products).
     */
    public List<Product> getAdminGoodsList() {
        return productRepository.findByProductTypeOrderByCreatedAtDesc(ProductType.GOODS);
    }

    /**
     * Tìm kiếm nhanh sản phẩm theo tên không phân biệt hoa thường (derived query).
     */
    public List<Product> searchByName(String keyword) {
        String trimmed = normalizeBlankToNull(keyword);
        if (trimmed == null) {
            return productRepository.findAll();
        }
        return productRepository.findByNameContainingIgnoreCase(trimmed);
    }

    private String normalizeBlankToNull(String value) {
        return (value != null && !value.isBlank()) ? value.trim() : null;
    }
}

