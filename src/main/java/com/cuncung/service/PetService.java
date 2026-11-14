package com.cuncung.service;

import com.cuncung.dto.request.PetRequest;
import com.cuncung.entity.Pet;
import com.cuncung.entity.User;
import com.cuncung.entity.enums.AppointmentStatus;
import com.cuncung.exception.AccessDeniedBusinessException;
import com.cuncung.exception.BusinessException;
import com.cuncung.exception.ResourceNotFoundException;
import com.cuncung.repository.AppointmentRepository;
import com.cuncung.repository.PetRepository;
import com.cuncung.repository.UserRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Dịch vụ quản lý thú cưng thuộc sở hữu của Khách hàng (BR-PET-01 -> BR-PET-03).
 */
@Service
@RequiredArgsConstructor
public class PetService {

    private static final List<AppointmentStatus> ACTIVE_STATUSES =
            List.of(AppointmentStatus.PENDING, AppointmentStatus.CONFIRMED);

    private final PetRepository petRepository;
    private final UserRepository userRepository;
    private final AppointmentRepository appointmentRepository;
    private final Clock clock;

    @Transactional(readOnly = true)
    public List<Pet> findMyPets(Long ownerId) {
        return petRepository.findByOwner_IdAndDeletedFalseOrderByCreatedAtDesc(ownerId);
    }

    @Transactional(readOnly = true)
    public Pet requireOwnedPet(Long petId, Long ownerId) {
        Pet pet = petRepository.findById(petId)
                .filter(p -> !p.isDeleted())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thú cưng."));
        if (!pet.getOwner().getId().equals(ownerId)) {
            throw new AccessDeniedBusinessException("Thú cưng này không thuộc quyền sở hữu của bạn.");
        }
        return pet;
    }

    @Transactional
    public Pet createPet(Long ownerId, PetRequest request) {
        validateBirthDate(request.getBirthDate());
        User owner = userRepository.findById(ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy khách hàng."));

        Pet pet = new Pet();
        pet.setOwner(owner);
        applyRequest(pet, request);
        pet.setDeleted(false);
        return petRepository.save(pet);
    }

    @Transactional
    public Pet updatePet(Long petId, Long ownerId, PetRequest request) {
        validateBirthDate(request.getBirthDate());
        Pet pet = requireOwnedPet(petId, ownerId);
        applyRequest(pet, request);
        return petRepository.save(pet);
    }

    @Transactional
    public void softDeletePet(Long petId, Long ownerId) {
        Pet pet = requireOwnedPet(petId, ownerId);
        LocalDateTime now = LocalDateTime.now(clock);
        boolean hasUpcoming = appointmentRepository.existsOverlappingPetAppointment(
                petId, now, now.plusYears(2), ACTIVE_STATUSES, null);
        if (hasUpcoming) {
            throw new BusinessException(
                    "Không thể xóa thú cưng '" + pet.getName()
                            + "' vì đang có lịch hẹn sắp tới. Vui lòng hủy lịch hẹn trước.");
        }
        pet.setDeleted(true);
        petRepository.save(pet);
    }

    private void validateBirthDate(LocalDate birthDate) {
        if (birthDate != null && birthDate.isAfter(LocalDate.now(clock))) {
            throw new BusinessException("Ngày sinh của thú cưng không được lớn hơn ngày hiện tại.");
        }
    }

    private void applyRequest(Pet pet, PetRequest request) {
        pet.setName(request.getName().trim());
        pet.setSpecies(request.getSpecies());
        pet.setBreed(request.getBreed() != null && !request.getBreed().isBlank() ? request.getBreed().trim() : null);
        pet.setGender(request.getGender());
        pet.setBirthDate(request.getBirthDate());
        pet.setWeightKg(request.getWeightKg());
        pet.setColor(request.getColor() != null && !request.getColor().isBlank() ? request.getColor().trim() : null);
        pet.setNeutered(request.isNeutered());
        pet.setNotes(request.getNotes() != null && !request.getNotes().isBlank() ? request.getNotes().trim() : null);
    }
}

