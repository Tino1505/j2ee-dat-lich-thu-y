package com.cuncung.commerce.presentation.admin;

import com.cuncung.commerce.application.CategoryService;
import com.cuncung.commerce.domain.Category;
import com.cuncung.commerce.domain.ProductType;
import com.cuncung.commerce.infrastructure.persistence.CategoryRepository;
import com.cuncung.commerce.infrastructure.persistence.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/categories")
@RequiredArgsConstructor
public class AdminCategoryController {

  private static final int PAGE_SIZE = 20;

  private final CategoryService categoryService;
  private final com.cuncung.commerce.application.CategoryManagementService management;
  private final CategoryRepository categoryRepository;
  private final ProductRepository productRepository;

  @GetMapping
  public String listCategories(
      @RequestParam(name = "keyword", required = false) String keyword,
      @RequestParam(name = "productType", required = false) ProductType productType,
      @RequestParam(name = "page", defaultValue = "0") int page,
      Model model) {

    String trimmedKeyword = keyword != null ? keyword.trim() : "";
    Page<Category> categoryPage =
        categoryService.searchCategories(productType, trimmedKeyword, page, PAGE_SIZE);

    model.addAttribute("categoryPage", categoryPage);
    model.addAttribute("categories", categoryPage.getContent());
    model.addAttribute("productTypes", ProductType.values());
    model.addAttribute("keyword", trimmedKeyword);
    model.addAttribute("selectedProductType", productType);
    return "admin/categories";
  }

  @PostMapping
  public String createCategory(
      @RequestParam("name") String name,
      @RequestParam("productType") ProductType productType,
      @RequestParam(name = "description", required = false) String description,
      RedirectAttributes redirectAttributes) {
    try {
      management.save(null, name, productType, description);
      redirectAttributes.addFlashAttribute("successMessage", "Đã cập nhật danh mục.");
    } catch (com.cuncung.platform.error.BusinessException ex) {
      redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
    }
    return "redirect:/admin/categories";
  }

  @PostMapping("/{id}/update")
  public String updateCategory(
      @PathVariable Long id,
      @RequestParam("name") String name,
      @RequestParam("productType") ProductType productType,
      @RequestParam(name = "description", required = false) String description,
      RedirectAttributes redirectAttributes) {
    try {
      management.save(id, name, productType, description);
      redirectAttributes.addFlashAttribute("successMessage", "Đã cập nhật danh mục.");
    } catch (com.cuncung.platform.error.BusinessException ex) {
      redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
    }
    return "redirect:/admin/categories";
  }

  @PostMapping("/{id}/toggle-active")
  public String toggleCategoryActive(@PathVariable Long id, RedirectAttributes redirectAttributes) {
    try {
      management.toggle(id);
      redirectAttributes.addFlashAttribute("successMessage", "Đã cập nhật danh mục.");
    } catch (com.cuncung.platform.error.BusinessException ex) {
      redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
    }
    return "redirect:/admin/categories";
  }

  @PostMapping("/{id}/delete")
  public String deleteCategory(@PathVariable Long id, RedirectAttributes redirectAttributes) {
    try {
      management.delete(id);
      redirectAttributes.addFlashAttribute("successMessage", "Đã cập nhật danh mục.");
    } catch (com.cuncung.platform.error.BusinessException ex) {
      redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
    }
    return "redirect:/admin/categories";
  }
}
