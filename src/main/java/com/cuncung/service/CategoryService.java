package com.cuncung.service;

import com.cuncung.entity.Category;
import com.cuncung.entity.enums.ProductType;
import com.cuncung.repository.CategoryRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service xử lý nghiệp vụ tìm kiếm, phân trang và truy vấn Danh mục (Category).
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CategoryService {

    private final CategoryRepository categoryRepository;

    /**
     * Tìm kiếm & phân trang danh mục trực tiếp tại DB cho trang Admin (/admin/categories).
     */
    public Page<Category> searchCategories(ProductType productType, String keyword, int page, int pageSize) {
        String queryKeyword = (keyword != null && !keyword.isBlank()) ? keyword.trim() : null;
        int safePage = Math.max(0, page);
        Sort sort = Sort.by(Sort.Direction.ASC, "id");

        Page<Category> result = categoryRepository.searchCategories(
                productType, queryKeyword, PageRequest.of(safePage, pageSize, sort));
        if (result.getTotalPages() > 0 && safePage >= result.getTotalPages()) {
            result = categoryRepository.searchCategories(
                    productType, queryKeyword, PageRequest.of(result.getTotalPages() - 1, pageSize, sort));
        }
        return result;
    }

    /**
     * Lấy danh sách danh mục đang hoạt động theo nhóm phân loại (PET hoặc GOODS).
     */
    public List<Category> getActiveCategoriesByType(ProductType productType) {
        return categoryRepository.findByProductTypeAndActiveTrueOrderByNameAsc(productType);
    }
}

