package com.cuncung.controller.admin;

import com.cuncung.entity.Category;
import com.cuncung.entity.Product;
import com.cuncung.entity.enums.ProductType;
import com.cuncung.exception.ResourceNotFoundException;
import com.cuncung.repository.CategoryRepository;
import com.cuncung.repository.ProductRepository;
import com.cuncung.service.CategoryService;
import com.cuncung.service.ProductService;
import java.math.BigDecimal;
import java.text.Normalizer;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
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
 * Controller quản lý Sản phẩm Hàng hóa & Phụ kiện (/admin/products – Product loại GOODS).
 */
@Controller
@RequestMapping("/admin/products")
@RequiredArgsConstructor
public class AdminProductController {

    private final ProductService productService;
    private final CategoryService categoryService;
    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    @GetMapping
    public String listProducts(Model model) {
        model.addAttribute("products", productService.getAdminGoodsList());
        model.addAttribute("goodsCategories", categoryService.getActiveCategoriesByType(ProductType.GOODS));
        return "admin/products";
    }

    @PostMapping
    @Transactional
    public String createProduct(
            @RequestParam("categoryId") Long categoryId,
            @RequestParam("sku") String sku,
            @RequestParam("name") String name,
            @RequestParam(name = "brand", required = false) String brand,
            @RequestParam("price") BigDecimal price,
            @RequestParam("stockQuantity") Integer stockQuantity,
            @RequestParam(name = "shortDescription", required = false) String shortDescription,
            RedirectAttributes redirectAttributes) {

        String normalizedSku = sku.trim().toUpperCase();
        if (productRepository.existsBySkuIgnoreCase(normalizedSku)) {
            redirectAttributes.addFlashAttribute("errorMessage", "Mã SKU '" + normalizedSku + "' đã tồn tại.");
            return "redirect:/admin/products";
        }

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy danh mục sản phẩm."));

        Product product = new Product();
        product.setCategory(category);
        product.setProductType(ProductType.GOODS);
        product.setSku(normalizedSku);
        product.setName(name.trim());
        product.setSlug(generateUniqueSlug(name, normalizedSku));
        product.setBrand(brand != null && !brand.isBlank() ? brand.trim() : null);
        product.setPrice(price);
        product.setStockQuantity(Math.max(0, stockQuantity));
        product.setShortDescription(shortDescription != null && !shortDescription.isBlank() ? shortDescription.trim() : null);
        product.setDescription(shortDescription != null && !shortDescription.isBlank() ? shortDescription.trim() : name.trim());
        product.setVisible(true);

        productRepository.save(product);
        redirectAttributes.addFlashAttribute("successMessage", "Đã thêm sản phẩm '" + product.getName() + "' thành công.");
        return "redirect:/admin/products";
    }

    @PostMapping("/{id}/update-stock-price")
    @Transactional
    public String updateStockAndPrice(
            @PathVariable Long id,
            @RequestParam("price") BigDecimal price,
            @RequestParam("stockQuantity") Integer stockQuantity,
            RedirectAttributes redirectAttributes) {

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sản phẩm."));
        product.setPrice(price);
        product.setStockQuantity(Math.max(0, stockQuantity));
        productRepository.save(product);
        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Đã cập nhật đơn giá & số lượng tồn kho cho '" + product.getName() + "'.");
        return "redirect:/admin/products";
    }

    @PostMapping("/{id}/toggle-visible")
    @Transactional
    public String toggleVisibility(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sản phẩm."));
        product.setVisible(!product.isVisible());
        productRepository.save(product);
        redirectAttributes.addFlashAttribute(
                "successMessage",
                (product.isVisible() ? "Đã mở bán lại " : "Đã tạm ẩn ") + "'" + product.getName() + "'.");
        return "redirect:/admin/products";
    }

    private String generateUniqueSlug(String name, String sku) {
        String base = Normalizer.normalize(name, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .replace('đ', 'd')
                .replace('Đ', 'd')
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("(^-|-$)", "");
        String candidate = base + "-" + sku.toLowerCase(Locale.ROOT);
        return candidate.length() > 210 ? candidate.substring(0, 210) : candidate;
    }
}

