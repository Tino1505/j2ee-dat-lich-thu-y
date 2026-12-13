package com.cuncung.commerce.presentation.admin;

import com.cuncung.billing.application.*;
import com.cuncung.clinical.application.*;
import com.cuncung.commerce.application.*;
import com.cuncung.commerce.domain.ProductType;
import com.cuncung.customer.application.*;
import com.cuncung.identity.application.*;
import com.cuncung.operations.application.*;
import com.cuncung.platform.application.*;
import com.cuncung.platform.error.BusinessException;
import com.cuncung.reporting.application.*;
import com.cuncung.scheduling.application.*;
import java.math.BigDecimal;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/products")
@RequiredArgsConstructor
public class AdminProductController {
  private final ProductService productService;
  private final CategoryService categoryService;
  private final ProductManagementService management;

  @GetMapping
  public String listProducts(Model model) {
    model.addAttribute("products", productService.getAdminGoodsList());
    model.addAttribute(
        "goodsCategories", categoryService.getActiveCategoriesByType(ProductType.GOODS));
    return "admin/products";
  }

  @PostMapping
  public String createProduct(
      @RequestParam Long categoryId,
      @RequestParam String sku,
      @RequestParam String name,
      @RequestParam(required = false) String brand,
      @RequestParam BigDecimal price,
      @RequestParam Integer stockQuantity,
      @RequestParam(required = false) String shortDescription,
      RedirectAttributes flash) {
    try {
      management.create(
          new ProductManagementService.Create(
              categoryId, sku, name, brand, price, stockQuantity, shortDescription));
      flash.addFlashAttribute("successMessage", "Đã thêm sản phẩm.");
    } catch (BusinessException ex) {
      flash.addFlashAttribute("errorMessage", ex.getMessage());
    }
    return "redirect:/admin/products";
  }

  @PostMapping("/{id}/update-stock-price")
  public String updateStockAndPrice(
      @PathVariable Long id,
      @RequestParam BigDecimal price,
      @RequestParam Integer stockQuantity,
      RedirectAttributes flash) {
    try {
      management.updateStockPrice(id, price, stockQuantity);
      flash.addFlashAttribute("successMessage", "Đã cập nhật giá và tồn kho.");
    } catch (BusinessException ex) {
      flash.addFlashAttribute("errorMessage", ex.getMessage());
    }
    return "redirect:/admin/products";
  }

  @PostMapping("/{id}/toggle-visible")
  public String toggleVisibility(@PathVariable Long id, RedirectAttributes flash) {
    management.toggle(id);
    flash.addFlashAttribute("successMessage", "Đã cập nhật trạng thái bán.");
    return "redirect:/admin/products";
  }
}
