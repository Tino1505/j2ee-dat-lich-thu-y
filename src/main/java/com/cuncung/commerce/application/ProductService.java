package com.cuncung.commerce.application;

import com.cuncung.commerce.domain.Product;
import com.cuncung.commerce.domain.ProductType;
import com.cuncung.commerce.infrastructure.persistence.ProductRepository;
import com.cuncung.customer.domain.Species;
import com.cuncung.platform.error.ResourceNotFoundException;
import java.math.BigDecimal;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductService {

  private final ProductRepository productRepository;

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

    Page<Product> result =
        productRepository.searchVisibleProducts(
            productType, categoryId, trimmedKeyword, minPrice, maxPrice, pageable);
    if (result.getTotalPages() > 0 && safePage >= result.getTotalPages()) {
      result =
          productRepository.searchVisibleProducts(
              productType,
              categoryId,
              trimmedKeyword,
              minPrice,
              maxPrice,
              PageRequest.of(result.getTotalPages() - 1, pageSize, sort));
    }
    return result;
  }

  public Product getVisibleProductBySlug(
      String slug, ProductType expectedType, String notFoundMessage) {
    return productRepository
        .findBySlugAndVisibleTrue(slug)
        .filter(p -> p.getProductType() == expectedType)
        .orElseThrow(() -> new ResourceNotFoundException(notFoundMessage));
  }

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
    Sort.Direction direction =
        "asc".equalsIgnoreCase(sortDir) ? Sort.Direction.ASC : Sort.Direction.DESC;
    String sortProperty =
        switch (sortBy != null ? sortBy : "createdAt") {
          case "name" -> "name";
          case "price" -> "price";
          case "stockQuantity" -> "stockQuantity";
          case "visible" -> "visible";
          default -> "createdAt";
        };
    Sort sort = Sort.by(direction, sortProperty).and(Sort.by(Sort.Direction.DESC, "id"));

    int safePage = Math.max(0, page);
    Page<Product> result =
        productRepository.searchAdminPetListings(
            ProductType.PET,
            categoryId,
            species,
            visible,
            normalizedStockStatus,
            trimmedKeyword,
            PageRequest.of(safePage, pageSize, sort));
    if (result.getTotalPages() > 0 && safePage >= result.getTotalPages()) {
      result =
          productRepository.searchAdminPetListings(
              ProductType.PET,
              categoryId,
              species,
              visible,
              normalizedStockStatus,
              trimmedKeyword,
              PageRequest.of(result.getTotalPages() - 1, pageSize, sort));
    }
    return result;
  }

  public List<Product> getAdminGoodsList() {
    return productRepository.findByProductTypeOrderByCreatedAtDesc(ProductType.GOODS);
  }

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
