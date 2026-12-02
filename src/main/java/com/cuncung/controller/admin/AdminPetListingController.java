package com.cuncung.controller.admin;

import com.cuncung.config.AppProperties;
import com.cuncung.entity.Category;
import com.cuncung.entity.Product;
import com.cuncung.entity.ProductPetDetail;
import com.cuncung.entity.enums.PetGender;
import com.cuncung.entity.enums.ProductType;
import com.cuncung.entity.enums.Species;
import com.cuncung.exception.ResourceNotFoundException;
import com.cuncung.repository.CartItemRepository;
import com.cuncung.repository.CategoryRepository;
import com.cuncung.repository.OrderItemRepository;
import com.cuncung.repository.ProductRepository;
import com.cuncung.service.CategoryService;
import com.cuncung.service.ProductService;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.text.Normalizer;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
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
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controller quản lý Thú cưng đang bán (/admin/pet-listings – Product loại PET + ProductPetDetail).
 */
@Controller
@RequestMapping("/admin/pet-listings")
@RequiredArgsConstructor
public class AdminPetListingController {

    private static final Set<String> ALLOWED_IMAGE_EXTENSIONS = Set.of("jpg", "jpeg", "png", "webp");
    private static final List<Species> PET_SALE_SPECIES = List.of(Species.DOG, Species.CAT);
    private static final int PAGE_SIZE = 20;

    private final ProductService productService;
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
        String normalizedStockStatus = stockStatus != null && !stockStatus.isBlank() ? stockStatus.trim() : null;
        String normalizedSortDir = "asc".equalsIgnoreCase(sortDir) ? "asc" : "desc";

        Page<Product> petPage = productService.searchAdminPetListings(
                categoryId, species, visible, normalizedStockStatus, trimmedKeyword,
                sortBy, normalizedSortDir, page, PAGE_SIZE);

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
    @Transactional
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

        String normalizedSku = sku.trim().toUpperCase(Locale.ROOT);
        if (productRepository.existsBySkuIgnoreCase(normalizedSku)) {
            redirectAttributes.addFlashAttribute("errorMessage", "Mã SKU '" + normalizedSku + "' đã tồn tại.");
            return "redirect:/admin/pet-listings";
        }

        try {
            Category category = findPetCategory(categoryId);
            String resolvedImageUrl = resolveImageUrl(imageFile, imageUrl, null, false);

            Product product = new Product();
            product.setProductType(ProductType.PET);
            product.setSlug(generateUniqueSlug(name, normalizedSku));

            ProductPetDetail detail = new ProductPetDetail();
            detail.setProduct(product);
            product.setPetDetail(detail);

            applyPetListingFields(
                    product, detail, category, normalizedSku, name, brand, price,
                    stockQuantity, resolvedImageUrl, visible, species, breed, gender,
                    ageMonths, color, vaccinated, dewormed, healthNote, shortDescription, description);

            productRepository.save(product);
            redirectAttributes.addFlashAttribute("successMessage", "Đã đăng bán thú cưng '" + product.getName() + "' thành công.");
        } catch (IllegalArgumentException | IOException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/pet-listings";
    }

    @PostMapping("/{id}/update")
    @Transactional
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

        Product product = findPetListingById(id);
        String normalizedSku = sku.trim().toUpperCase(Locale.ROOT);
        if (productRepository.existsBySkuIgnoreCaseAndIdNot(normalizedSku, id)) {
            redirectAttributes.addFlashAttribute("errorMessage", "Mã SKU '" + normalizedSku + "' đã thuộc về thú cưng khác.");
            return "redirect:/admin/pet-listings";
        }

        try {
            Category category = findPetCategory(categoryId);
            String resolvedImageUrl = resolveImageUrl(imageFile, imageUrl, product.getImageUrl(), clearImage);

            ProductPetDetail detail = product.getPetDetail();
            if (detail == null) {
                detail = new ProductPetDetail();
                detail.setProduct(product);
                product.setPetDetail(detail);
            }

            applyPetListingFields(
                    product, detail, category, normalizedSku, name, brand, price,
                    stockQuantity, resolvedImageUrl, visible, species, breed, gender,
                    ageMonths, color, vaccinated, dewormed, healthNote, shortDescription, description);

            productRepository.save(product);
            redirectAttributes.addFlashAttribute("successMessage", "Đã cập nhật thông tin '" + product.getName() + "'.");
        } catch (IllegalArgumentException | IOException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/pet-listings";
    }

    @PostMapping("/{id}/toggle-visible")
    @Transactional
    public String toggleVisibility(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        Product product = findPetListingById(id);
        product.setVisible(!product.isVisible());
        productRepository.save(product);
        redirectAttributes.addFlashAttribute(
                "successMessage",
                (product.isVisible() ? "Đã kích hoạt hiển thị " : "Đã tạm ẩn ") + "'" + product.getName() + "'.");
        return "redirect:/admin/pet-listings";
    }

    @PostMapping("/{id}/delete")
    @Transactional
    public String deletePetListing(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        Product product = findPetListingById(id);
        long orderCount = orderItemRepository.countByProduct_Id(id);
        if (orderCount > 0) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Không thể xóa '" + product.getName() + "' vì đã nằm trong " + orderCount
                            + " đơn hàng. Vui lòng sử dụng nút Tạm ẩn.");
            return "redirect:/admin/pet-listings";
        }
        cartItemRepository.deleteByProduct_Id(id);
        productRepository.delete(product);
        redirectAttributes.addFlashAttribute("successMessage", "Đã xóa thú cưng '" + product.getName() + "'.");
        return "redirect:/admin/pet-listings";
    }

    @PostMapping("/{id}/update-stock-price")
    @Transactional
    public String updateStockAndPrice(
            @PathVariable Long id,
            @RequestParam("price") BigDecimal price,
            @RequestParam("stockQuantity") Integer stockQuantity,
            RedirectAttributes redirectAttributes) {

        if (price == null || price.compareTo(BigDecimal.ZERO) < 0) {
            redirectAttributes.addFlashAttribute("errorMessage", "Giá bán không hợp lệ.");
            return "redirect:/admin/pet-listings";
        }

        Product product = findPetListingById(id);
        product.setPrice(price);
        product.setStockQuantity(Math.max(0, stockQuantity != null ? stockQuantity : 0));
        productRepository.save(product);
        redirectAttributes.addFlashAttribute("successMessage", "Đã cập nhật giá & số lượng tồn cho '" + product.getName() + "'.");
        return "redirect:/admin/pet-listings";
    }

    private Product findPetListingById(Long id) {
        return productRepository.findWithDetailsById(id)
                .filter(p -> p.getProductType() == ProductType.PET)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thú cưng đang bán."));
    }

    private Category findPetCategory(Long categoryId) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy danh mục thú cưng."));
        if (category.getProductType() != ProductType.PET) {
            throw new IllegalArgumentException("Danh mục đã chọn không thuộc nhóm Thú cưng.");
        }
        return category;
    }

    private void applyPetListingFields(
            Product product,
            ProductPetDetail detail,
            Category category,
            String normalizedSku,
            String name,
            String brand,
            BigDecimal price,
            Integer stockQuantity,
            String resolvedImageUrl,
            boolean visible,
            Species species,
            String breed,
            PetGender gender,
            Integer ageMonths,
            String color,
            boolean vaccinated,
            boolean dewormed,
            String healthNote,
            String shortDescription,
            String description) {

        if (price == null || price.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Giá bán phải lớn hơn hoặc bằng 0.");
        }
        if (ageMonths == null || ageMonths < 1) {
            throw new IllegalArgumentException("Tuổi thú cưng phải từ 1 tháng trở lên.");
        }

        String trimmedName = name.trim();
        String trimmedShort = trimToNull(shortDescription);
        String trimmedDesc = trimToNull(description);

        product.setCategory(category);
        product.setSku(normalizedSku);
        product.setName(trimmedName);
        product.setBrand(trimToNull(brand));
        product.setPrice(price);
        product.setStockQuantity(Math.max(0, stockQuantity != null ? stockQuantity : 1));
        product.setImageUrl(resolvedImageUrl);
        product.setVisible(visible);
        product.setShortDescription(trimmedShort);
        product.setDescription(trimmedDesc != null ? trimmedDesc : trimmedShort);

        detail.setSpecies(species);
        detail.setBreed(breed.trim());
        detail.setGender(gender);
        detail.setAgeMonths(ageMonths);
        detail.setColor(trimToNull(color));
        detail.setVaccinated(vaccinated);
        detail.setDewormed(dewormed);
        detail.setHealthNote(trimToNull(healthNote));
    }

    private String resolveImageUrl(
            MultipartFile imageFile,
            String imageUrlInput,
            String currentImageUrl,
            boolean clearImage) throws IOException {

        if (imageFile != null && !imageFile.isEmpty()) {
            return saveUploadedPetImage(imageFile);
        }
        if (clearImage) {
            return null;
        }
        String trimmedUrl = trimToNull(imageUrlInput);
        if (trimmedUrl == null) {
            return currentImageUrl;
        }
        if (!trimmedUrl.startsWith("/") && !trimmedUrl.startsWith("http://") && !trimmedUrl.startsWith("https://")) {
            throw new IllegalArgumentException("Đường dẫn ảnh phải bắt đầu bằng '/', 'http://' hoặc 'https://'.");
        }
        return trimmedUrl;
    }

    private String saveUploadedPetImage(MultipartFile imageFile) throws IOException {
        String contentType = imageFile.getContentType();
        if (contentType == null || !contentType.toLowerCase(Locale.ROOT).startsWith("image/")) {
            throw new IllegalArgumentException("Tệp tải lên phải là hình ảnh hợp lệ (JPG, PNG, WEBP).");
        }
        String originalName = imageFile.getOriginalFilename() != null ? imageFile.getOriginalFilename() : "";
        int dotIndex = originalName.lastIndexOf('.');
        String ext = dotIndex >= 0 ? originalName.substring(dotIndex + 1).toLowerCase(Locale.ROOT) : "";
        if (!ALLOWED_IMAGE_EXTENSIONS.contains(ext)) {
            throw new IllegalArgumentException("Chỉ hỗ trợ ảnh định dạng .jpg, .jpeg, .png hoặc .webp.");
        }

        Path petsUploadDir = Paths.get(appProperties.getUpload().getDir(), "pets").toAbsolutePath().normalize();
        Files.createDirectories(petsUploadDir);
        String filename = UUID.randomUUID() + "." + ext;
        Path targetPath = petsUploadDir.resolve(filename).normalize();
        if (!targetPath.startsWith(petsUploadDir)) {
            throw new IllegalArgumentException("Đường dẫn tệp không hợp lệ.");
        }
        try (InputStream inputStream = imageFile.getInputStream()) {
            Files.copy(inputStream, targetPath, StandardCopyOption.REPLACE_EXISTING);
        }
        return "/uploads/pets/" + filename;
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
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
        if (candidate.length() > 210) {
            candidate = candidate.substring(0, 210);
        }
        if (!productRepository.existsBySlugIgnoreCase(candidate)) {
            return candidate;
        }
        return (candidate.length() > 195 ? candidate.substring(0, 195) : candidate)
                + "-" + UUID.randomUUID().toString().substring(0, 8);
    }
}
