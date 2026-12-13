package com.cuncung.platform.infrastructure.config;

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
import com.cuncung.platform.domain.*;
import com.cuncung.platform.infrastructure.persistence.*;
import com.cuncung.scheduling.domain.*;
import com.cuncung.scheduling.infrastructure.persistence.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Profile({"demo", "test"})
@RequiredArgsConstructor
public class DemoData implements CommandLineRunner {
  private final RoleRepository roles;
  private final UserRepository users;
  private final CustomerProfileRepository customers;
  private final DoctorProfileRepository doctors;
  private final DoctorScheduleRepository schedules;
  private final PetRepository pets;
  private final ServiceItemRepository services;
  private final ServiceResourceRepository resources;
  private final CategoryRepository categories;
  private final ProductRepository products;
  private final ExpenseCategoryRepository expenseCategories;
  private final AppointmentRepository appointments;
  private final MedicalRecordRepository medicalRecords;
  private final PasswordEncoder encoder;
  private final Clock clock;

  @Override
  @Transactional
  public void run(String... args) {
    if (users.count() > 0) return;
    Map<RoleName, Role> roleMap = new EnumMap<>(RoleName.class);
    for (RoleName name : RoleName.values()) {
      Role role = new Role();
      role.setName(name);
      roleMap.put(name, roles.save(role));
    }
    User admin =
        user(
            "admin@cuncung.vn",
            "Quản lý phòng khám",
            "0901000001",
            roleMap.get(RoleName.ROLE_ADMIN),
            true);
    User minh =
        user(
            "bs.minh@cuncung.vn",
            "Nguyễn Hoàng Minh",
            "0901000002",
            roleMap.get(RoleName.ROLE_DOCTOR),
            true);
    User lan =
        user(
            "bs.lan@cuncung.vn",
            "Trần Ngọc Lan",
            "0901000003",
            roleMap.get(RoleName.ROLE_DOCTOR),
            true);
    DoctorProfile doctor = doctor(minh, "Nội khoa & sức khỏe tổng quát", "CC-001", 8);
    doctor(lan, "Da liễu & chăm sóc mèo", "CC-002", 6);
    List<User> owners = new ArrayList<>();
    String[] names = {"Lê Minh Anh", "Phạm Khánh Linh", "Trần Quang Huy", "Nguyễn Thảo Nhi"};
    String[] petNames = {"Milo", "Miu", "Bông", "Đậu"};
    for (int i = 1; i <= 4; i++) {
      User owner =
          user(
              "khach" + i + "@cuncung.vn",
              names[i - 1],
              "090200000" + i,
              roleMap.get(RoleName.ROLE_CUSTOMER),
              true);
      owners.add(owner);
      CustomerProfile profile = new CustomerProfile();
      profile.setUser(owner);
      profile.setAddress("Bình Thạnh, TP. Hồ Chí Minh");
      customers.save(profile);
      Pet pet = new Pet();
      pet.setOwner(owner);
      pet.setName(petNames[i - 1]);
      pet.setSpecies(i % 2 == 0 ? Species.CAT : Species.DOG);
      pet.setGender(PetGender.FEMALE);
      pet.setWeightKg(new BigDecimal("4.20"));
      pet.setBreed(i % 2 == 0 ? "Anh lông ngắn" : "Poodle");
      pet.setBirthDate(LocalDate.now(clock).minusYears(2));
      pets.save(pet);
    }
    ServiceResource resource = new ServiceResource();
    resource.setCode("SPA");
    resource.setName("Khu chăm sóc & làm đẹp");
    resource.setCapacity(2);
    resource.setOpenTime(LocalTime.of(8, 0));
    resource.setCloseTime(LocalTime.of(20, 0));
    resources.save(resource);
    ServiceItem general =
        service(
            "VET-GENERAL",
            "Khám sức khỏe tổng quát",
            ServiceType.VET_EXAM,
            "150000",
            30,
            "Kiểm tra thể trạng, tư vấn dinh dưỡng và chăm sóc phù hợp cho thú cưng.",
            "vet-general.jpg",
            null);
    service(
        "VET-VACCINE",
        "Tư vấn & tiêm phòng",
        ServiceType.VET_EXAM,
        "250000",
        30,
        "Khám sàng lọc và tư vấn lịch tiêm theo độ tuổi, tình trạng sức khỏe.",
        "vet-vaccine.jpg",
        null);
    service(
        "VET-DERMA",
        "Khám da liễu",
        ServiceType.VET_EXAM,
        "200000",
        30,
        "Thăm khám các vấn đề về da, lông và ký sinh trùng.",
        "vet-derma.svg",
        null);
    service(
        "GRM-BATH",
        "Tắm sạch & sấy bồng",
        ServiceType.GROOMING,
        "180000",
        60,
        "Làm sạch nhẹ nhàng, sấy khô và chải lông gọn gàng.",
        "grm-bath.jpg",
        resource);
    service(
        "GRM-FULL",
        "Spa & tạo kiểu",
        ServiceType.GROOMING,
        "350000",
        90,
        "Tắm, chải, cắt tỉa và tạo kiểu theo tình trạng bộ lông.",
        "grm-full-spa.svg",
        resource);
    Category category = new Category();
    category.setName("Thức ăn & chăm sóc");
    category.setSlug("thuc-an-cham-soc");
    category.setProductType(ProductType.GOODS);
    categories.save(category);
    product(
        category,
        "FOOD-01",
        "Thức ăn cho chó trưởng thành",
        "thuc-an-cho",
        "Royal Canin",
        "320000",
        20,
        "/images/pets/default-product.svg");
    product(
        category,
        "CARE-01",
        "Lược chải lông mềm",
        "luoc-chai-long",
        "Pet Care",
        "95000",
        12,
        "/images/pets/default-product.svg");
    product(
        category,
        "CARE-02",
        "Dầu gội dịu nhẹ",
        "dau-goi-diu-nhe",
        "Pet Care",
        "165000",
        8,
        "/images/pets/default-product.svg");
    Category petCategory = new Category();
    petCategory.setName("Thú cưng");
    petCategory.setSlug("thu-cung");
    petCategory.setProductType(ProductType.PET);
    categories.save(petCategory);
    for (int i = 0; i < 2; i++) {
      Product product =
          product(
              petCategory,
              "PET-00" + i,
              i == 0 ? "Poodle Tiny" : "Corgi Pembroke",
              i == 0 ? "cho-poodle-tiny-mau-nau-do-3-thang" : "corgi-pembroke",
              "Cún Cưng",
              i == 0 ? "6500000" : "9500000",
              1,
              i == 0 ? "/images/pets/poodle-tiny.jpg" : "/images/pets/corgi-pembroke.jpg");
      ProductPetDetail detail = new ProductPetDetail();
      detail.setProduct(product);
      detail.setSpecies(Species.DOG);
      detail.setBreed(i == 0 ? "Poodle" : "Corgi");
      detail.setGender(PetGender.MALE);
      detail.setAgeMonths(4);
      product.setPetDetail(detail);
      products.save(product);
    }
    ExpenseCategory expense = new ExpenseCategory();
    expense.setName("Vận hành phòng khám");
    expenseCategories.save(expense);

    LocalDate today = LocalDate.now(clock);
    for (int i = 0; i < 3; i++) {
      Appointment appointment = new Appointment();
      appointment.setCode("APT-DEMO-" + i);
      appointment.setCustomer(owners.get(i));
      appointment.setPet(
          pets.findByOwner_IdAndDeletedFalseOrderByCreatedAtDesc(owners.get(i).getId()).getFirst());
      appointment.setService(general);
      appointment.setDoctor(doctor);
      appointment.setPrice(general.getPrice());
      appointment.setCreatedBy(admin);
      appointment.setStartAt(today.atTime(9 + i * 2, 0));
      appointment.setEndAt(appointment.getStartAt().plusMinutes(30));
      appointment.setStatus(AppointmentStatus.CONFIRMED);
      appointments.save(appointment);
    }
    Appointment past = new Appointment();
    past.setCode("APT-DEMO-HISTORY");
    past.setCustomer(owners.getFirst());
    past.setPet(
        pets.findByOwner_IdAndDeletedFalseOrderByCreatedAtDesc(owners.getFirst().getId())
            .getFirst());
    past.setService(general);
    past.setDoctor(doctor);
    past.setPrice(general.getPrice());
    past.setCreatedBy(admin);
    past.setStartAt(today.minusDays(7).atTime(9, 0));
    past.setEndAt(past.getStartAt().plusMinutes(30));
    past.setStatus(AppointmentStatus.COMPLETED);
    past.setCompletedAt(past.getEndAt());
    appointments.save(past);
    MedicalRecord record = new MedicalRecord();
    record.setCode("MR-DEMO-HISTORY");
    record.setAppointment(past);
    record.setSymptoms("Ngứa và rụng lông nhẹ");
    record.setDiagnosis("Theo dõi kích ứng da");
    record.setTreatment("Chăm sóc da theo hướng dẫn, giữ vùng da sạch và khô.");
    record.setNotes("Tái khám để đánh giá đáp ứng.");
    record.setWeightKg(new BigDecimal("4.2"));
    record.setFinalized(true);
    record.setFinalizedAt(past.getEndAt());
    record.setFollowUpDate(today.plusDays(2));
    medicalRecords.save(record);
  }

  private User user(String email, String name, String phone, Role role, boolean verified) {
    User user = new User();
    user.setEmail(email);
    user.setFullName(name);
    user.setPhone(phone);
    user.setRole(role);
    user.setPasswordHash(encoder.encode("Test@123"));
    user.setPhoneVerified(verified);
    return users.save(user);
  }

  private DoctorProfile doctor(User user, String specialty, String license, int years) {
    DoctorProfile doctor = new DoctorProfile();
    doctor.setUser(user);
    doctor.setSpecialization(specialty);
    doctor.setLicenseNumber(license);
    doctor.setYearsOfExperience(years);
    doctor.setBio("Đồng hành cùng chủ nuôi trong việc theo dõi sức khỏe và chăm sóc thú cưng.");
    doctors.save(doctor);
    for (int day = 1; day <= 7; day++) {
      DoctorSchedule schedule = new DoctorSchedule();
      schedule.setDoctor(doctor);
      schedule.setDayOfWeek(day);
      schedule.setStartTime(LocalTime.of(8, 0));
      schedule.setEndTime(LocalTime.of(20, 0));
      schedules.save(schedule);
    }
    return doctor;
  }

  private ServiceItem service(
      String code,
      String name,
      ServiceType type,
      String price,
      int duration,
      String description,
      String image,
      ServiceResource resource) {
    ServiceItem service = new ServiceItem();
    service.setCode(code);
    service.setName(name);
    service.setServiceType(type);
    service.setPrice(new BigDecimal(price));
    service.setDurationMinutes(duration);
    service.setDescription(description);
    service.setImageUrl("/images/services/" + image);
    service.setResource(resource);
    return services.save(service);
  }

  private Product product(
      Category category,
      String sku,
      String name,
      String slug,
      String brand,
      String price,
      int stock,
      String image) {
    Product product = new Product();
    product.setCategory(category);
    product.setProductType(category.getProductType());
    product.setSku(sku);
    product.setName(name);
    product.setSlug(slug);
    product.setBrand(brand);
    product.setPrice(new BigDecimal(price));
    product.setStockQuantity(stock);
    product.setImageUrl(image);
    product.setShortDescription("Thông tin và giá bán được cập nhật tại cửa hàng.");
    return products.save(product);
  }
}
