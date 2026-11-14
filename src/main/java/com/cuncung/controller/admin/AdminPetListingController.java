package com.cuncung.controller.admin;

import com.cuncung.entity.Category;
import com.cuncung.entity.Product;
import com.cuncung.entity.ProductPetDetail;
import com.cuncung.entity.enums.PetGender;
import com.cuncung.entity.enums.ProductType;
import com.cuncung.entity.enums.Species;
import com.cuncung.exception.ResourceNotFoundException;
import com.cuncung.repository.CategoryRepository;
import com.cuncung.repository.ProductRepository;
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
 * Controller quản lý Thú cưng đang bán (/admin/pet-listings – Product loại PET + ProductPetDetail).
 */
@Controller
@RequestMapping("/admin/pet-listings")
@RequiredArgsConstructor
public class AdminPetListingController {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    @GetMapping
    public String listPetListings(Model model) {
        model.addAttribute("petListings", productRepository.findByProductTypeOrderByCreatedAtDesc(ProductType.PET));
        model.addAttribute("petCategories", categoryRepository.findByProductTypeAndActiveTrueOrderByNameAsc(ProductType.PET));
        model.addAttribute("speciesList", Species.values());
        model.addAttribute("petGenders", PetGender.values());
        return "admin/pet-listings";
    }

    @PostMapping
    @Transactional
    public String createPetListing(
            @RequestParam("categoryId") Long categoryId,
            @RequestParam("sku") String sku,
            @RequestParam("name") String name,
            @RequestParam("price") BigDecimal price,
            @RequestParam("species") Species species,
            @RequestParam("breed") String breed,
            @RequestParam("gender") PetGender gender,
            @RequestParam("ageMonths") Integer ageMonths,
            @RequestParam(name = "color", required = false) String color,
            @RequestParam(name = "vaccinated", defaultValue = "false") boolean vaccinated,
            @RequestParam(name = "dewormed", defaultValue = "false") boolean dewormed,
            @RequestParam(name = "healthNote", required = false) String healthNote,
            @RequestParam(name = "shortDescription", required = false) String shortDescription,
            RedirectAttributes redirectAttributes) {

        String normalizedSku = sku.trim().toUpperCase();
        if (productRepository.existsBySkuIgnoreCase(normalizedSku)) {
            redirectAttributes.addFlashAttribute("errorMessage", "Mã SKU '" + normalizedSku + "' đã tồn tại.");
            return "redirect:/admin/pet-listings";
        }

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy danh mục thú cưng."));

        Product product = new Product();
        product.setCategory(category);
        product.setProductType(ProductType.PET);
        product.setSku(normalizedSku);
        product.setName(name.trim());
        product.setSlug(generateUniqueSlug(name, normalizedSku));
        product.setPrice(price);
        product.setStockQuantity(1);
        product.setShortDescription(shortDescription != null && !shortDescription.isBlank() ? shortDescription.trim() : null);
        product.setDescription(healthNote != null && !healthNote.isBlank() ? healthNote.trim() : name.trim());
        product.setVisible(true);

        ProductPetDetail detail = new ProductPetDetail();
        detail.setProduct(product);
        detail.setSpecies(species);
        detail.setBreed(breed.trim());
        detail.setGender(gender);
        detail.setAgeMonths(ageMonths);
        detail.setColor(color != null && !color.isBlank() ? color.trim() : null);
        detail.setVaccinated(vaccinated);
        detail.setDewormed(dewormed);
        detail.setHealthNote(healthNote != null && !healthNote.isBlank() ? healthNote.trim() : null);
        product.setPetDetail(detail);

        productRepository.save(product);
        redirectAttributes.addFlashAttribute("successMessage", "Đã đăng bán thú cưng '" + product.getName() + "' thành công.");
        return "redirect:/admin/pet-listings";
    }

    @PostMapping("/{id}/toggle-visible")
    @Transactional
    public String toggleVisibility(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thú cưng đang bán."));
        product.setVisible(!product.isVisible());
        productRepository.save(product);
        redirectAttributes.addFlashAttribute(
                "successMessage",
                (product.isVisible() ? "Đã hiển thị " : "Đã ẩn ") + "'" + product.getName() + "' trên cửa hàng.");
        return "redirect:/admin/pet-listings";
    }

    @PostMapping("/{id}/update-stock-price")
    @Transactional
    public String updateStockAndPrice(
            @PathVariable Long id,
            @RequestParam("price") BigDecimal price,
            @RequestParam("stockQuantity") Integer stockQuantity,
            RedirectAttributes redirectAttributes) {

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thú cưng đang bán."));
        product.setPrice(price);
        product.setStockQuantity(Math.min(1, Math.max(0, stockQuantity)));
        productRepository.save(product);
        redirectAttributes.addFlashAttribute("successMessage", "Đã cập nhật giá & trạng thái còn/đã bán cho '" + product.getName() + "'.");
        return "redirect:/admin/pet-listings";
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

