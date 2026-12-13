package com.cuncung.commerce.presentation.admin;

import com.cuncung.commerce.application.CategoryService;
import com.cuncung.commerce.application.ProductService;
import com.cuncung.commerce.domain.Product;
import com.cuncung.commerce.domain.ProductType;
import com.cuncung.commerce.infrastructure.persistence.CartItemRepository;
import com.cuncung.commerce.infrastructure.persistence.CategoryRepository;
import com.cuncung.commerce.infrastructure.persistence.OrderItemRepository;
import com.cuncung.commerce.infrastructure.persistence.ProductRepository;
import com.cuncung.customer.domain.PetGender;
import com.cuncung.customer.domain.Species;
import com.cuncung.platform.infrastructure.config.AppProperties;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/pet-listings")
@RequiredArgsConstructor
public class AdminPetListingController {

  private static final Set<String> ALLOWED_IMAGE_EXTENSIONS = Set.of("jpg", "jpeg", "png", "webp");
  private static final List<Species> PET_SALE_SPECIES = List.of(Species.DOG, Species.CAT);
  private static final int PAGE_SIZE = 20;

  private final ProductService productService;
  private final com.cuncung.commerce.application.PetListingManagementService management;
  private final CategoryService categoryService;
  private final ProductRepository productRepository;
  private final CategoryRepository categoryRepository;
  private final OrderItemRepository orderItemRepository;
  private final CartItemRepository cartItemRepository;
  private final AppProperties appProperties;

  @GetMapping
  public String listPetListings(
      @RequestParam(required = false) String keyword,
      @RequestParam(required = false) Long categoryId,
      @RequestParam(required = false) Species species,
      @RequestParam(required = false) Boolean visible,
      @RequestParam(required = false) String stockStatus,
      @RequestParam(defaultValue = "createdAt") String sortBy,
      @RequestParam(defaultValue = "desc") String sortDir,
      @RequestParam(defaultValue = "0") int page,
      Model model) {

    String trimmedKeyword = keyword != null && !keyword.isBlank() ? keyword.trim() : null;
    String normalizedStockStatus =
        stockStatus != null && !stockStatus.isBlank() ? stockStatus.trim() : null;
    String normalizedSortDir = "asc".equalsIgnoreCase(sortDir) ? "asc" : "desc";

    Page<Product> petPage =
        productService.searchAdminPetListings(
            categoryId,
            species,
            visible,
            normalizedStockStatus,
            trimmedKeyword,
            sortBy,
            normalizedSortDir,
            page,
            PAGE_SIZE);

    model.addAttribute("petPage", petPage);
    model.addAttribute("petListings", petPage.getContent());
    model.addAttribute("totalPetsCount", petPage.getTotalElements());
    model.addAttribute("petCategories", categoryService.getActiveCategoriesByType(ProductType.PET));
    model.addAttribute("speciesList", PET_SALE_SPECIES);
    model.addAttribute("petGenders", PetGender.values());
    model.addAttribute("keyword", trimmedKeyword);
    model.addAttribute("selectedCategoryId", categoryId);
    model.addAttribute("selectedSpecies", species);
    model.addAttribute("selectedVisible", visible);
    model.addAttribute("selectedStockStatus", normalizedStockStatus);
    model.addAttribute("sortBy", sortBy);
    model.addAttribute("sortDir", normalizedSortDir);
    return "admin/pet-listings";
  }

  @PostMapping
  public String createPetListing(
      @RequestParam("categoryId") Long categoryId,
      @RequestParam("sku") String sku,
      @RequestParam("name") String name,
      @RequestParam(name = "brand", required = false) String brand,
      @RequestParam("price") BigDecimal price,
      @RequestParam(name = "stockQuantity", defaultValue = "1") Integer stockQuantity,
      @RequestParam("species") Species species,
      @RequestParam("breed") String breed,
      @RequestParam("gender") PetGender gender,
      @RequestParam("ageMonths") Integer ageMonths,
      @RequestParam(name = "color", required = false) String color,
      @RequestParam(name = "vaccinated", defaultValue = "false") boolean vaccinated,
      @RequestParam(name = "dewormed", defaultValue = "false") boolean dewormed,
      @RequestParam(name = "healthNote", required = false) String healthNote,
      @RequestParam(name = "shortDescription", required = false) String shortDescription,
      @RequestParam(name = "description", required = false) String description,
      @RequestParam(name = "imageUrl", required = false) String imageUrl,
      @RequestParam(name = "imageFile", required = false) MultipartFile imageFile,
      @RequestParam(name = "visible", defaultValue = "true") boolean visible,
      RedirectAttributes redirectAttributes) {
    try {
      management.save(
          null,
          categoryId,
          sku,
          name,
          brand,
          price,
          stockQuantity,
          species,
          breed,
          gender,
          ageMonths,
          color,
          vaccinated,
          dewormed,
          healthNote,
          shortDescription,
          description,
          imageUrl,
          imageFile,
          visible,
          false);
      redirectAttributes.addFlashAttribute("successMessage", "Đã lưu thông tin thú cưng.");
    } catch (IllegalArgumentException | IOException ex) {
      redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
    }
    return "redirect:/admin/pet-listings";
  }

  @PostMapping("/{id}/update")
  public String updatePetListing(
      @PathVariable Long id,
      @RequestParam("categoryId") Long categoryId,
      @RequestParam("sku") String sku,
      @RequestParam("name") String name,
      @RequestParam(name = "brand", required = false) String brand,
      @RequestParam("price") BigDecimal price,
      @RequestParam(name = "stockQuantity", defaultValue = "1") Integer stockQuantity,
      @RequestParam("species") Species species,
      @RequestParam("breed") String breed,
      @RequestParam("gender") PetGender gender,
      @RequestParam("ageMonths") Integer ageMonths,
      @RequestParam(name = "color", required = false) String color,
      @RequestParam(name = "vaccinated", defaultValue = "false") boolean vaccinated,
      @RequestParam(name = "dewormed", defaultValue = "false") boolean dewormed,
      @RequestParam(name = "healthNote", required = false) String healthNote,
      @RequestParam(name = "shortDescription", required = false) String shortDescription,
      @RequestParam(name = "description", required = false) String description,
      @RequestParam(name = "imageUrl", required = false) String imageUrl,
      @RequestParam(name = "imageFile", required = false) MultipartFile imageFile,
      @RequestParam(name = "clearImage", defaultValue = "false") boolean clearImage,
      @RequestParam(name = "visible", defaultValue = "true") boolean visible,
      RedirectAttributes redirectAttributes) {
    try {
      management.save(
          id,
          categoryId,
          sku,
          name,
          brand,
          price,
          stockQuantity,
          species,
          breed,
          gender,
          ageMonths,
          color,
          vaccinated,
          dewormed,
          healthNote,
          shortDescription,
          description,
          imageUrl,
          imageFile,
          visible,
          clearImage);
      redirectAttributes.addFlashAttribute("successMessage", "Đã lưu thông tin thú cưng.");
    } catch (IllegalArgumentException | IOException ex) {
      redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
    }
    return "redirect:/admin/pet-listings";
  }

  @PostMapping("/{id}/toggle-visible")
  public String toggleVisibility(@PathVariable Long id, RedirectAttributes redirectAttributes) {
    try {
      management.toggle(id);
      redirectAttributes.addFlashAttribute("successMessage", "Đã cập nhật thông tin thú cưng.");
    } catch (IllegalArgumentException ex) {
      redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
    }
    return "redirect:/admin/pet-listings";
  }

  @PostMapping("/{id}/delete")
  public String deletePetListing(@PathVariable Long id, RedirectAttributes redirectAttributes) {
    try {
      management.delete(id);
      redirectAttributes.addFlashAttribute("successMessage", "Đã cập nhật thông tin thú cưng.");
    } catch (IllegalArgumentException ex) {
      redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
    }
    return "redirect:/admin/pet-listings";
  }

  @PostMapping("/{id}/update-stock-price")
  public String updateStockAndPrice(
      @PathVariable Long id,
      @RequestParam("price") BigDecimal price,
      @RequestParam("stockQuantity") Integer stockQuantity,
      RedirectAttributes redirectAttributes) {
    try {
      management.stock(id, price, stockQuantity);
      redirectAttributes.addFlashAttribute("successMessage", "Đã cập nhật thông tin thú cưng.");
    } catch (IllegalArgumentException ex) {
      redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
    }
    return "redirect:/admin/pet-listings";
  }
}
