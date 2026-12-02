package com.cuncung.controller.admin;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.cuncung.entity.Category;
import com.cuncung.entity.Product;
import com.cuncung.entity.User;
import com.cuncung.entity.enums.ProductType;
import com.cuncung.repository.CategoryRepository;
import com.cuncung.repository.ProductRepository;
import com.cuncung.repository.UserRepository;
import com.cuncung.security.CustomUserDetails;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AdminPetListingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ProductRepository productRepository;

    private CustomUserDetails adminPrincipal() {
        User admin = userRepository.findByEmailIgnoreCase("admin@cuncung.vn").orElseThrow();
        return new CustomUserDetails(admin);
    }

    @Test
    @DisplayName("GET /admin/pet-listings hiển thị bộ lọc, nút Tạo mới, cột Ảnh và lọc đúng theo từ khóa/loài")
    void adminPetListingsShouldRenderFilterAndResults() throws Exception {
        mockMvc.perform(get("/admin/pet-listings")
                        .param("keyword", "Poodle")
                        .param("species", "DOG")
                        .param("visible", "true")
                        .with(user(adminPrincipal())))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Tạo mới")))
                .andExpect(content().string(containsString("createPetModal")))
                .andExpect(content().string(containsString("editPetModal")))
                .andExpect(content().string(containsString("js-edit-pet")))
                .andExpect(content().string(not(containsString("update-stock-price"))))
                .andExpect(content().string(containsString("Chó Poodle Tiny màu Nâu Đỏ")))
                .andExpect(content().string(containsString("/images/pets/poodle-tiny.jpg")));
    }

    @Test
    @DisplayName("Tạo mới thú cưng từ Admin lưu đủ trường và map đúng lên trang chi tiết /pets/{slug}")
    void createPetListingShouldMapCorrectlyToPublicDetailPage() throws Exception {
        Category dogCategory = categoryRepository.findByProductTypeAndActiveTrueOrderByNameAsc(ProductType.PET)
                .stream()
                .findFirst()
                .orElseThrow();

        mockMvc.perform(multipart("/admin/pet-listings")
                        .param("categoryId", String.valueOf(dogCategory.getId()))
                        .param("sku", "PET-TEST-999")
                        .param("name", "Chó Shiba Inu Vàng Kem 3 tháng")
                        .param("brand", "Cún Cưng Kennel")
                        .param("price", "12500000")
                        .param("stockQuantity", "3")
                        .param("species", "DOG")
                        .param("breed", "Shiba Inu")
                        .param("gender", "MALE")
                        .param("ageMonths", "3")
                        .param("color", "Vàng kem")
                        .param("vaccinated", "true")
                        .param("dewormed", "true")
                        .param("healthNote", "Sổ tiêm 2 mũi đầy đủ")
                        .param("shortDescription", "Bé Shiba mặt cười siêu đáng yêu")
                        .param("description", "Mô tả chi tiết riêng cho bé Shiba Inu")
                        .param("imageUrl", "/images/pets/corgi-pembroke.jpg")
                        .param("visible", "true")
                        .with(user(adminPrincipal()))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/pet-listings"));

        List<Product> sorted = productRepository.searchAdminPetListings(
                ProductType.PET,
                null,
                null,
                null,
                null,
                null,
                PageRequest.of(0, 20, Sort.by(Sort.Direction.DESC, "createdAt").and(Sort.by(Sort.Direction.DESC, "id"))))
                .getContent();
        assertThat(sorted).isNotEmpty();
        assertThat(sorted.get(0).getSku()).isEqualTo("PET-TEST-999");

        Product created = sorted.get(0);
        assertThat(created.getStockQuantity()).isEqualTo(3);
        assertThat(created.getDescription()).isEqualTo("Mô tả chi tiết riêng cho bé Shiba Inu");
        assertThat(created.getPetDetail().getHealthNote()).isEqualTo("Sổ tiêm 2 mũi đầy đủ");

        mockMvc.perform(get("/pets/" + created.getSlug()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Chó Shiba Inu Vàng Kem 3 tháng")))
                .andExpect(content().string(containsString("3 bé")))
                .andExpect(content().string(containsString("Sổ tiêm 2 mũi đầy đủ")))
                .andExpect(content().string(containsString("Mô tả chi tiết riêng cho bé Shiba Inu")))
                .andExpect(content().string(containsString("/images/pets/corgi-pembroke.jpg")));
    }

    @Test
    @DisplayName("Cập nhật đầy đủ & sửa nhanh tồn kho > 1 giữ nguyên slug /pets/cho-poodle-tiny-mau-nau-do-3-thang")
    void updatePetListingShouldPreserveSlugAndSyncPublicPage() throws Exception {
        Product poodle = productRepository.findBySlugAndVisibleTrue("cho-poodle-tiny-mau-nau-do-3-thang")
                .orElseThrow();

        mockMvc.perform(post("/admin/pet-listings/" + poodle.getId() + "/update-stock-price")
                        .param("price", "6800000")
                        .param("stockQuantity", "4")
                        .with(user(adminPrincipal()))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/pet-listings"));

        Product afterQuickUpdate = productRepository.findWithDetailsById(poodle.getId()).orElseThrow();
        assertThat(afterQuickUpdate.getPrice()).isEqualByComparingTo(new BigDecimal("6800000"));
        assertThat(afterQuickUpdate.getStockQuantity()).isEqualTo(4);

        mockMvc.perform(multipart("/admin/pet-listings/" + poodle.getId() + "/update")
                        .param("categoryId", String.valueOf(poodle.getCategory().getId()))
                        .param("sku", poodle.getSku())
                        .param("name", poodle.getName())
                        .param("brand", "Cún Cưng VIP")
                        .param("price", "6900000")
                        .param("stockQuantity", "2")
                        .param("species", "DOG")
                        .param("breed", "Poodle Tiny")
                        .param("gender", "FEMALE")
                        .param("ageMonths", "3")
                        .param("color", "Nâu đỏ")
                        .param("vaccinated", "true")
                        .param("dewormed", "true")
                        .param("healthNote", "Đã tiêm 2 mũi Vanguard 7 bệnh")
                        .param("shortDescription", "Poodle Tiny mặt gấu siêu xinh")
                        .param("description", "Nội dung chi tiết mới cập nhật từ Admin")
                        .param("imageUrl", "/images/pets/poodle-tiny.jpg")
                        .param("visible", "true")
                        .with(user(adminPrincipal()))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/pet-listings"));

        mockMvc.perform(get("/pets/cho-poodle-tiny-mau-nau-do-3-thang"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("6.900.000")))
                .andExpect(content().string(containsString("2 bé")))
                .andExpect(content().string(containsString("Nội dung chi tiết mới cập nhật từ Admin")));
    }
}

