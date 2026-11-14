package com.cuncung.controller.publicsite;

import com.cuncung.entity.Product;
import com.cuncung.entity.enums.ProductType;
import com.cuncung.exception.ResourceNotFoundException;
import com.cuncung.repository.CategoryRepository;
import com.cuncung.repository.ProductRepository;
import java.math.BigDecimal;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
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

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    @GetMapping
    public String listPets(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(defaultValue = "0") int page,
            Model model) {

        Pageable pageable = PageRequest.of(Math.max(0, page), 8, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Product> petPage = productRepository.searchVisibleProducts(
                ProductType.PET, categoryId, keyword, minPrice, maxPrice, pageable);

        model.addAttribute("petPage", petPage);
        model.addAttribute("categories", categoryRepository.findByProductTypeAndActiveTrueOrderByNameAsc(ProductType.PET));
        model.addAttribute("selectedCategoryId", categoryId);
        model.addAttribute("keyword", keyword);
        model.addAttribute("minPrice", minPrice);
        model.addAttribute("maxPrice", maxPrice);
        return "public/pets";
    }

    @GetMapping("/{slug}")
    public String petDetail(@PathVariable String slug, Model model) {
        Product pet = productRepository.findBySlugAndVisibleTrue(slug)
                .filter(p -> p.getProductType() == ProductType.PET)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thú cưng đang bán với đường dẫn: " + slug));

        model.addAttribute("pet", pet);
        return "public/pet-detail";
    }
}

