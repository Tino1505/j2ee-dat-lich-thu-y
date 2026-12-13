package com.cuncung.commerce.application;

import com.cuncung.commerce.domain.Category;
import com.cuncung.commerce.domain.ProductType;
import com.cuncung.commerce.infrastructure.persistence.CategoryRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CategoryService {

  private final CategoryRepository categoryRepository;

  public Page<Category> searchCategories(
      ProductType productType, String keyword, int page, int pageSize) {
    String queryKeyword = (keyword != null && !keyword.isBlank()) ? keyword.trim() : null;
    int safePage = Math.max(0, page);
    Sort sort = Sort.by(Sort.Direction.ASC, "id");

    Page<Category> result =
        categoryRepository.searchCategories(
            productType, queryKeyword, PageRequest.of(safePage, pageSize, sort));
    if (result.getTotalPages() > 0 && safePage >= result.getTotalPages()) {
      result =
          categoryRepository.searchCategories(
              productType,
              queryKeyword,
              PageRequest.of(result.getTotalPages() - 1, pageSize, sort));
    }
    return result;
  }

  public List<Category> getActiveCategoriesByType(ProductType productType) {
    return categoryRepository.findByProductTypeAndActiveTrueOrderByNameAsc(productType);
  }
}
