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
 * Controller trang danh sách và chi tiết Thú cưng đang bán (/pets, /pets/{slug}).
 */
@Controller
@RequestMapping("/pets")
@RequiredArgsConstructor
public class PetListingController {

    private static final int PAGE_SIZE = 8;

    private final ProductService productService;
    private final CategoryService categoryService;

    @GetMapping
    public String listPets(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(defaultValue = "0") int page,
            Model model) {

        Page<Product> petPage = productService.searchVisibleProducts(
                ProductType.PET, categoryId, keyword, minPrice, maxPrice, page, PAGE_SIZE);

        model.addAttribute("petPage", petPage);
        model.addAttribute("categories", categoryService.getActiveCategoriesByType(ProductType.PET));
        model.addAttribute("selectedCategoryId", categoryId);
        model.addAttribute("keyword", keyword);
        model.addAttribute("minPrice", minPrice);
        model.addAttribute("maxPrice", maxPrice);
        return "public/pets";
    }

    @GetMapping("/{slug}")
    public String petDetail(@PathVariable String slug, Model model) {
        Product pet = productService.getVisibleProductBySlug(
                slug, ProductType.PET, "Không tìm thấy thú cưng đang bán với đường dẫn: " + slug);

        model.addAttribute("pet", pet);
        return "public/pet-detail";
    }
}
