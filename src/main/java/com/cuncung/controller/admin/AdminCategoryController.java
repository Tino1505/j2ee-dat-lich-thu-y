package com.cuncung.controller.admin;

import com.cuncung.entity.Category;
import com.cuncung.entity.enums.ProductType;
import com.cuncung.exception.ResourceNotFoundException;
import com.cuncung.repository.CategoryRepository;
import com.cuncung.repository.ProductRepository;
import com.cuncung.service.CategoryService;
import java.text.Normalizer;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controller quản lý Danh mục Thú cưng & Sản phẩm (/admin/categories).
 */
@Controller
@RequestMapping("/admin/categories")
@RequiredArgsConstructor
public class AdminCategoryController {

    private static final int PAGE_SIZE = 20;

    private final CategoryService categoryService;
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    @GetMapping
    public String listCategories(
            @RequestParam(name = "keyword", required = false) String keyword,
            @RequestParam(name = "productType", required = false) ProductType productType,
            @RequestParam(name = "page", defaultValue = "0") int page,
            Model model) {

        String trimmedKeyword = keyword != null ? keyword.trim() : "";
        Page<Category> categoryPage = categoryService.searchCategories(productType, trimmedKeyword, page, PAGE_SIZE);

        model.addAttribute("categoryPage", categoryPage);
        model.addAttribute("categories", categoryPage.getContent());
        model.addAttribute("productTypes", ProductType.values());
        model.addAttribute("keyword", trimmedKeyword);
        model.addAttribute("selectedProductType", productType);
        return "admin/categories";
    }

    @PostMapping
    @Transactional
    public String createCategory(
            @RequestParam("name") String name,
            @RequestParam("productType") ProductType productType,
            @RequestParam(name = "description", required = false) String description,
            RedirectAttributes redirectAttributes) {

        String trimmedName = name.trim();
        if (categoryRepository.existsByNameIgnoreCase(trimmedName)) {
            redirectAttributes.addFlashAttribute("errorMessage", "Danh mục '" + trimmedName + "' đã tồn tại.");
            return "redirect:/admin/categories";
        }

        String slug = Normalizer.normalize(trimmedName, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .replace('đ', 'd')
                .replace('Đ', 'd')
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("(^-|-$)", "");
        if (categoryRepository.existsBySlugIgnoreCase(slug)) {
            slug = slug + "-" + System.currentTimeMillis() % 1000;
        }

        Category category = new Category();
        category.setName(trimmedName);
        category.setSlug(slug);
        category.setProductType(productType);
        category.setDescription(description != null && !description.isBlank() ? description.trim() : null);
        category.setActive(true);
        categoryRepository.save(category);

        redirectAttributes.addFlashAttribute("successMessage", "Đã thêm danh mục '" + category.getName() + "' thành công.");
        return "redirect:/admin/categories";
    }

    @PostMapping("/{id}/update")
    @Transactional
    public String updateCategory(
            @PathVariable Long id,
            @RequestParam("name") String name,
            @RequestParam("productType") ProductType productType,
            @RequestParam(name = "description", required = false) String description,
            RedirectAttributes redirectAttributes) {

        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy danh mục."));
        String trimmedName = name.trim();
        if (categoryRepository.existsByNameIgnoreCaseAndIdNot(trimmedName, id)) {
            redirectAttributes.addFlashAttribute("errorMessage", "Tên danh mục '" + trimmedName + "' đã tồn tại.");
            return "redirect:/admin/categories";
        }

        category.setName(trimmedName);
        category.setProductType(productType);
        category.setDescription(description != null && !description.isBlank() ? description.trim() : null);
        categoryRepository.save(category);

        redirectAttributes.addFlashAttribute("successMessage", "Đã cập nhật danh mục '" + category.getName() + "' thành công.");
        return "redirect:/admin/categories";
    }

    @PostMapping("/{id}/toggle-active")
    @Transactional
    public String toggleCategoryActive(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy danh mục."));
        category.setActive(!category.isActive());
        categoryRepository.save(category);
        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Đã cập nhật trạng thái danh mục '" + category.getName() + "'.");
        return "redirect:/admin/categories";
    }

    @PostMapping("/{id}/delete")
    @Transactional
    public String deleteCategory(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy danh mục."));
        long linkedProducts = productRepository.countByCategory_Id(id);
        if (linkedProducts > 0) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Không thể xóa danh mục '" + category.getName() + "' vì đang có " + linkedProducts
                            + " sản phẩm/thú cưng liên kết. Hãy dùng nút Tạm ẩn.");
            return "redirect:/admin/categories";
        }

        categoryRepository.delete(category);
        redirectAttributes.addFlashAttribute("successMessage", "Đã xóa danh mục '" + category.getName() + "'.");
        return "redirect:/admin/categories";
    }
}

