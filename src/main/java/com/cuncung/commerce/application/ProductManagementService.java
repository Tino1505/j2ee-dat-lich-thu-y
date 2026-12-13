package com.cuncung.commerce.application;

import com.cuncung.billing.domain.*;
import com.cuncung.billing.infrastructure.persistence.*;
import com.cuncung.clinical.domain.*;
import com.cuncung.clinical.infrastructure.persistence.*;
import com.cuncung.commerce.domain.*;
import com.cuncung.commerce.infrastructure.persistence.*;
import com.cuncung.customer.domain.*;
import com.cuncung.customer.infrastructure.persistence.*;
import com.cuncung.identity.domain.*;
import com.cuncung.identity.infrastructure.persistence.*;
import com.cuncung.platform.application.AuditService;
import com.cuncung.platform.domain.*;
import com.cuncung.platform.error.*;
import com.cuncung.platform.infrastructure.persistence.*;
import com.cuncung.platform.presentation.error.*;
import com.cuncung.scheduling.domain.*;
import com.cuncung.scheduling.infrastructure.persistence.*;
import java.math.BigDecimal;
import java.text.Normalizer;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProductManagementService {
  private final ProductRepository products;
  private final CategoryRepository categories;
  private final AuditService audit;

  public record Create(
      Long categoryId,
      String sku,
      String name,
      String brand,
      BigDecimal price,
      Integer stockQuantity,
      String description) {}

  @Transactional
  public void create(Create request) {
    validate(request.price(), request.stockQuantity());
    if (request.name() == null
        || request.name().isBlank()
        || request.name().length() > 200
        || request.sku() == null
        || !request.sku().matches("[a-zA-Z0-9_-]{1,50}"))
      throw new BusinessException("Tên và mã sản phẩm không hợp lệ.");
    String sku = request.sku().toUpperCase(Locale.ROOT);
    if (products.existsBySkuIgnoreCase(sku)) throw new BusinessException("Mã sản phẩm đã tồn tại.");
    Category category =
        categories
            .findById(request.categoryId())
            .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy danh mục."));
    if (category.getProductType() != ProductType.GOODS)
      throw new BusinessException("Chọn danh mục sản phẩm.");
    Product product = new Product();
    product.setCategory(category);
    product.setProductType(ProductType.GOODS);
    product.setSku(sku);
    product.setName(request.name().trim());
    String slug =
        Normalizer.normalize(request.name(), Normalizer.Form.NFD)
            .replaceAll("\\p{M}", "")
            .replace('đ', 'd')
            .replace('Đ', 'd')
            .toLowerCase(Locale.ROOT)
            .replaceAll("[^a-z0-9]+", "-");
    product.setSlug(
        slug.substring(0, Math.min(150, slug.length())) + "-" + sku.toLowerCase(Locale.ROOT));
    product.setBrand(request.brand());
    product.setPrice(request.price());
    product.setStockQuantity(request.stockQuantity());
    product.setShortDescription(request.description());
    product.setDescription(request.description());
    products.save(product);
    audit.record("PRODUCT_CREATED", "Product", product.getId(), sku);
  }

  @Transactional
  public void updateStockPrice(Long id, BigDecimal price, Integer stock) {
    validate(price, stock);
    Product product =
        products
            .findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sản phẩm."));
    product.setPrice(price);
    product.setStockQuantity(stock);
    audit.record("PRODUCT_STOCK_CHANGED", "Product", id, "Tồn kho: " + stock);
  }

  @Transactional
  public void toggle(Long id) {
    Product product =
        products
            .findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sản phẩm."));
    product.setVisible(!product.isVisible());
    audit.record("PRODUCT_VISIBILITY_CHANGED", "Product", id, null);
  }

  private void validate(BigDecimal price, Integer stock) {
    if (price == null || price.signum() < 0 || price.precision() > 16 || stock == null || stock < 0)
      throw new BusinessException("Giá và số lượng tồn kho phải lớn hơn hoặc bằng 0.");
  }
}
