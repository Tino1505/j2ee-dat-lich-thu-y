package com.cuncung.controller.publicsite;

import com.cuncung.entity.Product;
import com.cuncung.entity.enums.ProductType;
import com.cuncung.service.CategoryService;
import com.cuncung.service.ProductService;
import java.math.BigDecimal;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Controller trang danh sách và chi tiết Sản phẩm & Phụ kiện (/products, /products/{slug}).
 */
@Controller
@RequestMapping("/products")
@RequiredArgsConstructor
public class ProductController {

    private static final int PAGE_SIZE = 8;

    private final ProductService productService;
    private final CategoryService categoryService;

    @GetMapping
    public String listProducts(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(defaultValue = "0") int page,
            Model model) {

        Page<Product> productPage = productService.searchVisibleProducts(
                ProductType.GOODS, categoryId, keyword, minPrice, maxPrice, page, PAGE_SIZE);

        model.addAttribute("productPage", productPage);
        model.addAttribute("categories", categoryService.getActiveCategoriesByType(ProductType.GOODS));
        model.addAttribute("selectedCategoryId", categoryId);
        model.addAttribute("keyword", keyword);
        model.addAttribute("minPrice", minPrice);
        model.addAttribute("maxPrice", maxPrice);
        return "public/products";
    }

    @GetMapping("/{slug}")
    public String productDetail(@PathVariable String slug, Model model) {
        Product product = productService.getVisibleProductBySlug(
                slug, ProductType.GOODS, "Không tìm thấy sản phẩm với đường dẫn: " + slug);

        model.addAttribute("product", product);
        return "public/product-detail";
    }
}
