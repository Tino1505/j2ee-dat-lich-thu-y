package com.cuncung.commerce.application;

import com.cuncung.commerce.domain.Category;
import com.cuncung.commerce.domain.Product;
import com.cuncung.commerce.domain.ProductPetDetail;
import com.cuncung.commerce.domain.ProductType;
import com.cuncung.commerce.infrastructure.persistence.CartItemRepository;
import com.cuncung.commerce.infrastructure.persistence.CategoryRepository;
import com.cuncung.commerce.infrastructure.persistence.OrderItemRepository;
import com.cuncung.commerce.infrastructure.persistence.ProductRepository;
import com.cuncung.customer.domain.PetGender;
import com.cuncung.customer.domain.Species;
import com.cuncung.platform.application.AuditService;
import com.cuncung.platform.error.ResourceNotFoundException;
import com.cuncung.platform.infrastructure.config.AppProperties;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.Normalizer;
import java.util.Locale;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@org.springframework.stereotype.Service
@RequiredArgsConstructor
public class PetListingManagementService {
  private final ProductRepository productRepository;
  private final CategoryRepository categoryRepository;
  private final OrderItemRepository orderItemRepository;
  private final CartItemRepository cartItemRepository;
  private final AppProperties appProperties;
  private final AuditService audit;

  @Transactional
  public Product save(
      Long id,
      Long categoryId,
      String sku,
      String name,
      String brand,
      BigDecimal price,
      Integer stockQuantity,
      Species species,
      String breed,
      PetGender gender,
      Integer ageMonths,
      String color,
      boolean vaccinated,
      boolean dewormed,
      String healthNote,
      String shortDescription,
      String description,
      String imageUrl,
      MultipartFile imageFile,
      boolean visible,
      boolean clearImage)
      throws IOException {
    if (sku == null
        || !sku.matches("[A-Za-z0-9_-]{1,50}")
        || name == null
        || name.isBlank()
        || name.length() > 200
        || breed == null
        || breed.isBlank()
        || breed.length() > 100
        || stockQuantity == null
        || stockQuantity < 0)
      throw new IllegalArgumentException("Kiểm tra tên, mã, giống và số lượng thú cưng.");
    String normalizedSku = sku.toUpperCase(Locale.ROOT);
    if (id == null
        ? productRepository.existsBySkuIgnoreCase(normalizedSku)
        : productRepository.existsBySkuIgnoreCaseAndIdNot(normalizedSku, id))
      throw new IllegalArgumentException("Mã thú cưng đã tồn tại.");
    Product product = id == null ? new Product() : findPetListingById(id);
    Category category = findPetCategory(categoryId);
    if (id == null) {
      product.setProductType(ProductType.PET);
      product.setSlug(generateUniqueSlug(name, normalizedSku));
    }
    String image = resolveImageUrl(imageFile, imageUrl, product.getImageUrl(), clearImage);
    ProductPetDetail detail = product.getPetDetail();
    if (detail == null) {
      detail = new ProductPetDetail();
      detail.setProduct(product);
      product.setPetDetail(detail);
    }
    applyPetListingFields(
        product,
        detail,
        category,
        normalizedSku,
        name,
        brand,
        price,
        stockQuantity,
        image,
        visible,
        species,
        breed,
        gender,
        ageMonths,
        color,
        vaccinated,
        dewormed,
        healthNote,
        shortDescription,
        description);
    productRepository.save(product);
    audit.record(
        id == null ? "PET_LISTING_CREATED" : "PET_LISTING_UPDATED",
        "Product",
        product.getId(),
        normalizedSku);
    return product;
  }

  @Transactional
  public void toggle(Long id) {
    Product product = findPetListingById(id);
    product.setVisible(!product.isVisible());
    audit.record("PET_LISTING_STATUS_CHANGED", "Product", id, null);
  }

  @Transactional
  public void delete(Long id) {
    Product product = findPetListingById(id);
    if (orderItemRepository.countByProduct_Id(id) > 0)
      throw new IllegalArgumentException("Thú cưng đã có đơn hàng. Dùng thao tác tạm ẩn.");
    cartItemRepository.deleteByProduct_Id(id);
    productRepository.delete(product);
    audit.record("PET_LISTING_DELETED", "Product", id, null);
  }

  @Transactional
  public void stock(Long id, BigDecimal price, Integer quantity) {
    if (price == null || price.signum() < 0 || quantity == null || quantity < 0)
      throw new IllegalArgumentException("Giá và số lượng phải lớn hơn hoặc bằng 0.");
    Product product = findPetListingById(id);
    product.setPrice(price);
    product.setStockQuantity(quantity);
    audit.record("PET_LISTING_STOCK_CHANGED", "Product", id, "Tồn kho: " + quantity);
  }

  private Product findPetListingById(Long id) {
    return productRepository
        .findWithDetailsById(id)
        .filter(p -> p.getProductType() == ProductType.PET)
        .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thú cưng đang bán."));
  }

  private Category findPetCategory(Long categoryId) {
    Category category =
        categoryRepository
            .findById(categoryId)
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
      MultipartFile imageFile, String imageUrlInput, String currentImageUrl, boolean clearImage)
      throws IOException {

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
    if (!trimmedUrl.startsWith("/images/") && !trimmedUrl.startsWith("/uploads/")) {
      throw new IllegalArgumentException("Chọn ảnh đã lưu trong hệ thống hoặc tải ảnh từ máy.");
    }
    return trimmedUrl;
  }

  private String saveUploadedPetImage(MultipartFile imageFile) throws IOException {
    if (imageFile.getSize() > 5 * 1024 * 1024)
      throw new IllegalArgumentException("Ảnh không được vượt quá 5 MB.");
    java.awt.image.BufferedImage image;
    try (var stream = imageFile.getInputStream();
        var input = javax.imageio.ImageIO.createImageInputStream(stream)) {
      var readers = javax.imageio.ImageIO.getImageReaders(input);
      if (!readers.hasNext())
        throw new IllegalArgumentException("Tệp không phải ảnh JPG hoặc PNG hợp lệ.");
      var reader = readers.next();
      String format = reader.getFormatName();
      if (!format.equalsIgnoreCase("JPEG") && !format.equalsIgnoreCase("PNG")) {
        reader.dispose();
        throw new IllegalArgumentException("Chỉ nhận ảnh JPG hoặc PNG.");
      }

      try {
        reader.setInput(input);
        long pixels = (long) reader.getWidth(0) * reader.getHeight(0);
        if (pixels > 20_000_000 || pixels < 1)
          throw new IllegalArgumentException("Kích thước ảnh vượt giới hạn 20 triệu điểm ảnh.");
        image = reader.read(0);
      } finally {
        reader.dispose();
      }
    }
    String filename = java.util.UUID.randomUUID() + ".png";
    Path uploadDir =
        Paths.get(appProperties.getUpload().getDir()).toAbsolutePath().normalize().resolve("pets");
    Files.createDirectories(uploadDir);
    javax.imageio.ImageIO.write(image, "png", uploadDir.resolve(filename).toFile());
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
    String base =
        Normalizer.normalize(name, Normalizer.Form.NFD)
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
        + "-"
        + UUID.randomUUID().toString().substring(0, 8);
  }
}
