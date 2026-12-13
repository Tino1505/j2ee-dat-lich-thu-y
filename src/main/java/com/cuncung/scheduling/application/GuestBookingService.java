package com.cuncung.scheduling.application;

import com.cuncung.customer.domain.CustomerProfile;
import com.cuncung.customer.domain.Pet;
import com.cuncung.customer.domain.PetGender;
import com.cuncung.customer.infrastructure.persistence.CustomerProfileRepository;
import com.cuncung.customer.infrastructure.persistence.PetRepository;
import com.cuncung.identity.domain.Role;
import com.cuncung.identity.domain.RoleName;
import com.cuncung.identity.domain.User;
import com.cuncung.identity.infrastructure.persistence.RoleRepository;
import com.cuncung.identity.infrastructure.persistence.UserRepository;
import com.cuncung.platform.error.BusinessException;
import com.cuncung.scheduling.application.dto.request.BookingRequest;
import com.cuncung.scheduling.application.dto.request.GuestBookingRequest;
import com.cuncung.scheduling.domain.Appointment;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class GuestBookingService {

  private final UserRepository userRepository;
  private final RoleRepository roleRepository;
  private final CustomerProfileRepository customerProfileRepository;
  private final PetRepository petRepository;
  private final PasswordEncoder passwordEncoder;
  private final AppointmentService appointmentService;

  @Transactional
  public Appointment bookByGuest(GuestBookingRequest request) {
    String email = normalizeOptionalEmail(request.getGuestEmail());
    String phone = request.getGuestPhone().trim();
    String fullName = request.getGuestFullName().trim();

    User guestUser = createGuestIdentity(fullName, phone, email);
    Pet pet = resolveOrCreateGuestPet(guestUser, request);

    BookingRequest bookingReq = new BookingRequest();
    bookingReq.setPetId(pet.getId());
    bookingReq.setServiceId(request.getServiceId());
    bookingReq.setDoctorId(request.getDoctorId());
    bookingReq.setBookingDate(request.getBookingDate());
    bookingReq.setStartTime(request.getStartTime());

    String note = request.getCustomerNote() != null ? request.getCustomerNote().trim() : "";
    if (request.getExtraPetNames() != null && !request.getExtraPetNames().isBlank()) {
      String prefix = "[Thú cưng đi cùng: " + request.getExtraPetNames().trim() + "]";
      note = note.isEmpty() ? prefix : prefix + " " + note;
      if (note.length() > 500) {
        note = note.substring(0, 500);
      }
    }
    bookingReq.setCustomerNote(note.isEmpty() ? null : note);

    return appointmentService.bookForResolvedCustomer(guestUser, bookingReq);
  }

  @Transactional
  public Appointment bookByStaffForNewCustomer(
      Long staffUserId, Long doctorId, GuestBookingRequest request) {
    String email = normalizeOptionalEmail(request.getGuestEmail());
    String phone = request.getGuestPhone().trim();
    String fullName = request.getGuestFullName().trim();

    User customer = resolveOrCreateGuestUser(fullName, phone, email);
    Pet pet = resolveOrCreateGuestPet(customer, request);

    BookingRequest bookingReq = new BookingRequest();
    bookingReq.setPetId(pet.getId());
    bookingReq.setServiceId(request.getServiceId());
    bookingReq.setDoctorId(doctorId);
    bookingReq.setBookingDate(request.getBookingDate());
    bookingReq.setStartTime(request.getStartTime());
    bookingReq.setCustomerNote(
        request.getCustomerNote() != null && !request.getCustomerNote().isBlank()
            ? request.getCustomerNote().trim()
            : null);

    return appointmentService.bookByStaffForCustomer(staffUserId, customer.getId(), bookingReq);
  }

  private String normalizeOptionalEmail(String rawEmail) {
    if (rawEmail == null) {
      return null;
    }
    String trimmed = rawEmail.trim().toLowerCase();
    return trimmed.isEmpty() ? null : trimmed;
  }

  private String generateFallbackGuestEmail(String phone) {
    String base = "guest." + phone + "@guest.cuncung.local";
    if (userRepository.findByEmailIgnoreCase(base).isEmpty()) {
      return base;
    }
    return "guest."
        + phone
        + "."
        + UUID.randomUUID().toString().substring(0, 6)
        + "@guest.cuncung.local";
  }

  private User createGuestIdentity(String fullName, String phone, String email) {
    if (userRepository.existsByPhone(phone)
        || (email != null && userRepository.existsByEmailIgnoreCase(email))) {
      throw new BusinessException(
          "Thông tin liên hệ đã có hồ sơ. Vui lòng đăng nhập hoặc đặt lịch qua nhân viên tại quầy.");
    }
    return resolveOrCreateGuestUser(fullName, phone, email);
  }

  private User resolveOrCreateGuestUser(String fullName, String phone, String email) {
    if (email != null) {
      Optional<User> byEmail = userRepository.findByEmailIgnoreCase(email);
      if (byEmail.isPresent()) {
        User existing = byEmail.get();
        ensureCustomerRole(existing);
        return existing;
      }
    }

    Optional<User> byPhone = userRepository.findByPhone(phone);
    if (byPhone.isPresent()) {
      User existing = byPhone.get();
      ensureCustomerRole(existing);
      return existing;
    }

    Role customerRole =
        roleRepository
            .findByName(RoleName.ROLE_CUSTOMER)
            .orElseThrow(
                () -> new BusinessException("Không tìm thấy vai trò Khách hàng trong hệ thống."));

    User created = new User();
    created.setRole(customerRole);
    created.setEmail(email != null ? email : generateFallbackGuestEmail(phone));
    created.setFullName(fullName);
    created.setPhone(phone);
    created.setPasswordHash(passwordEncoder.encode("Guest@" + UUID.randomUUID()));
    created.setPhoneVerified(false);
    created.setEnabled(true);
    User savedUser = userRepository.save(created);

    CustomerProfile profile = new CustomerProfile();
    profile.setUser(savedUser);
    customerProfileRepository.save(profile);

    return savedUser;
  }

  private void ensureCustomerRole(User user) {
    if (user.getRole() != null && user.getRole().getName() != RoleName.ROLE_CUSTOMER) {
      throw new BusinessException(
          "Email hoặc số điện thoại này thuộc tài khoản nhân sự hệ thống. Vui lòng dùng thông tin khách hàng khác.");
    }
    if (!user.isEnabled()) {
      throw new BusinessException(
          "Tài khoản khách hàng này hiện đang bị khóa. Vui lòng liên hệ cửa hàng.");
    }
  }

  private Pet resolveOrCreateGuestPet(User owner, GuestBookingRequest request) {
    String petName = request.getPetName().trim();
    List<Pet> ownerPets =
        petRepository.findByOwner_IdAndDeletedFalseOrderByCreatedAtDesc(owner.getId());

    Optional<Pet> existing =
        ownerPets.stream()
            .filter(
                p ->
                    p.getName().equalsIgnoreCase(petName)
                        && p.getSpecies() == request.getPetSpecies())
            .findFirst();
    if (existing.isPresent()) {
      return existing.get();
    }

    Pet pet = new Pet();
    pet.setOwner(owner);
    pet.setName(petName);
    pet.setSpecies(request.getPetSpecies());
    pet.setBreed(
        request.getPetBreed() != null && !request.getPetBreed().isBlank()
            ? request.getPetBreed().trim()
            : null);
    pet.setWeightKg(request.getPetWeightKg());
    pet.setGender(PetGender.UNKNOWN);
    pet.setNeutered(false);
    pet.setDeleted(false);
    return petRepository.save(pet);
  }
}
