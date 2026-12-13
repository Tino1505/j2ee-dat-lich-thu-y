package com.cuncung.commerce.application;

import com.cuncung.billing.domain.*;
import com.cuncung.billing.infrastructure.persistence.*;
import com.cuncung.clinical.domain.*;
import com.cuncung.clinical.infrastructure.persistence.*;
import com.cuncung.commerce.domain.*;
import com.cuncung.commerce.domain.ProductType;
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
import java.text.Normalizer;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CategoryManagementService {
  private final CategoryRepository categories;
  private final ProductRepository products;
  private final AuditService audit;

  @Transactional
  public void save(Long id, String name, ProductType type, String description) {
    if (name == null
        || name.isBlank()
        || name.length() > 100
        || description != null && description.length() > 500)
      throw new BusinessException("Tên hoặc mô tả danh mục không hợp lệ.");
    String normalized = name.trim();
    if (id == null
        ? categories.existsByNameIgnoreCase(normalized)
        : categories.existsByNameIgnoreCaseAndIdNot(normalized, id))
      throw new BusinessException("Tên danh mục đã tồn tại.");
    Category category = id == null ? new Category() : categories.findById(id).orElseThrow();
    if (id != null && category.getProductType() != type && products.countByCategory_Id(id) > 0)
      throw new BusinessException("Không đổi nhóm của danh mục đã có sản phẩm.");
    category.setName(normalized);
    category.setProductType(type);
    category.setDescription(description);
    if (id == null) {
      String slug =
          Normalizer.normalize(normalized, Normalizer.Form.NFD)
              .replaceAll("\\p{M}", "")
              .replace('đ', 'd')
              .replace('Đ', 'd')
              .toLowerCase(Locale.ROOT)
              .replaceAll("[^a-z0-9]+", "-");
      category.setSlug(slug + "-" + java.util.UUID.randomUUID().toString().substring(0, 8));
    }
    categories.save(category);
    audit.record("CATEGORY_SAVED", "Category", category.getId(), normalized);
  }

  @Transactional
  public void toggle(Long id) {
    var category = categories.findById(id).orElseThrow();
    category.setActive(!category.isActive());
    audit.record("CATEGORY_STATUS_CHANGED", "Category", id, null);
  }

  @Transactional
  public void delete(Long id) {
    if (products.countByCategory_Id(id) > 0)
      throw new BusinessException("Danh mục đã có sản phẩm. Dùng thao tác tạm ẩn.");
    categories.deleteById(id);
    audit.record("CATEGORY_DELETED", "Category", id, null);
  }
}
