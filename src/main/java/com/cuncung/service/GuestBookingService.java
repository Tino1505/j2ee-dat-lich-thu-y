package com.cuncung.service;

import com.cuncung.dto.request.BookingRequest;
import com.cuncung.dto.request.GuestBookingRequest;
import com.cuncung.entity.Appointment;
import com.cuncung.entity.CustomerProfile;
import com.cuncung.entity.Pet;
import com.cuncung.entity.Role;
import com.cuncung.entity.User;
import com.cuncung.entity.enums.PetGender;
import com.cuncung.entity.enums.RoleName;
import com.cuncung.exception.BusinessException;
import com.cuncung.repository.CustomerProfileRepository;
import com.cuncung.repository.PetRepository;
import com.cuncung.repository.RoleRepository;
import com.cuncung.repository.UserRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Dịch vụ xử lý đặt lịch hẹn cho Khách chưa đăng nhập (Guest Booking):
 * - Tự tìm hoặc tạo hồ sơ User (ROLE_CUSTOMER) và Pet tương ứng (không sửa DB schema).
 * - Ủy quyền sang AppointmentService để áp dụng đầy đủ khóa bi quan PESSIMISTIC_WRITE chống trùng lịch bác sĩ.
 */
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

        User guestUser = resolveOrCreateGuestUser(fullName, phone, email);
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

    /**
     * Bác sĩ tạo mới khách hàng (nếu chưa tồn tại) + thú cưng và đặt lịch giúp khách (trạng thái CONFIRMED).
     */
    @Transactional
    public Appointment bookByStaffForNewCustomer(Long staffUserId, Long doctorId, GuestBookingRequest request) {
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
        bookingReq.setCustomerNote(request.getCustomerNote() != null && !request.getCustomerNote().isBlank()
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
        return "guest." + phone + "." + UUID.randomUUID().toString().substring(0, 6) + "@guest.cuncung.local";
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

        Role customerRole = roleRepository.findByName(RoleName.ROLE_CUSTOMER)
                .orElseThrow(() -> new BusinessException("Không tìm thấy vai trò Khách hàng trong hệ thống."));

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
            throw new BusinessException("Tài khoản khách hàng này hiện đang bị khóa. Vui lòng liên hệ cửa hàng.");
        }
    }

    private Pet resolveOrCreateGuestPet(User owner, GuestBookingRequest request) {
        String petName = request.getPetName().trim();
        List<Pet> ownerPets = petRepository.findByOwner_IdAndDeletedFalseOrderByCreatedAtDesc(owner.getId());

        Optional<Pet> existing = ownerPets.stream()
                .filter(p -> p.getName().equalsIgnoreCase(petName) && p.getSpecies() == request.getPetSpecies())
                .findFirst();
        if (existing.isPresent()) {
            return existing.get();
        }

        Pet pet = new Pet();
        pet.setOwner(owner);
        pet.setName(petName);
        pet.setSpecies(request.getPetSpecies());
        pet.setBreed(request.getPetBreed() != null && !request.getPetBreed().isBlank()
                ? request.getPetBreed().trim()
                : null);
        pet.setWeightKg(request.getPetWeightKg());
        pet.setGender(PetGender.UNKNOWN);
        pet.setNeutered(false);
        pet.setDeleted(false);
        return petRepository.save(pet);
    }
}
