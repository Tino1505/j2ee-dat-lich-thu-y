package com.cuncung.controller.customer;

import com.cuncung.dto.request.PetRequest;
import com.cuncung.entity.Pet;
import com.cuncung.entity.enums.PetGender;
import com.cuncung.entity.enums.Species;
import com.cuncung.exception.AccessDeniedBusinessException;
import com.cuncung.exception.BusinessException;
import com.cuncung.security.CurrentUser;
import com.cuncung.service.MedicalRecordService;
import com.cuncung.service.PetService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controller quản lý danh sách Thú cưng của Khách hàng (/customer/pets).
 */
@Controller
@RequestMapping("/customer/pets")
@RequiredArgsConstructor
public class MyPetController {

    private final CurrentUser currentUser;
    private final PetService petService;
    private final MedicalRecordService medicalRecordService;

    @GetMapping
    public String myPets(
            @RequestParam(name = "returnToBooking", defaultValue = "false") boolean returnToBooking,
            Model model) {
        Long userId = currentUser.requireUserId();
        model.addAttribute("pets", petService.findMyPets(userId));
        model.addAttribute("speciesList", Species.values());
        model.addAttribute("genderList", PetGender.values());
        model.addAttribute("returnToBooking", returnToBooking);
        if (!model.containsAttribute("petRequest")) {
            PetRequest defaultForm = new PetRequest();
            defaultForm.setSpecies(Species.DOG);
            defaultForm.setGender(PetGender.MALE);
            model.addAttribute("petRequest", defaultForm);
        }
        return "customer/pets";
    }

    @GetMapping("/{id}")
    public String petDetail(@PathVariable Long id, Model model) {
        Long userId = currentUser.requireUserId();
        Pet pet = petService.requireOwnedPet(id, userId);
        model.addAttribute("pet", pet);
        model.addAttribute("medicalRecords", medicalRecordService.getRecordsByPet(pet.getId()));
        return "customer/pet-detail";
    }

    @PostMapping
    public String createPet(
            @Valid @ModelAttribute("petRequest") PetRequest petRequest,
            BindingResult bindingResult,
            @RequestParam(name = "returnToBooking", defaultValue = "false") boolean returnToBooking,
            Model model,
            RedirectAttributes redirectAttributes) {

        Long userId = currentUser.requireUserId();
        if (bindingResult.hasErrors()) {
            model.addAttribute("pets", petService.findMyPets(userId));
            model.addAttribute("speciesList", Species.values());
            model.addAttribute("genderList", PetGender.values());
            model.addAttribute("returnToBooking", returnToBooking);
            return "customer/pets";
        }

        try {
            Pet created = petService.createPet(userId, petRequest);
            redirectAttributes.addFlashAttribute("successMessage", "Đã thêm thú cưng '" + created.getName() + "' vào hồ sơ của bạn!");
            if (returnToBooking) {
                return "redirect:/customer/booking?petId=" + created.getId();
            }
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            if (returnToBooking) {
                return "redirect:/customer/pets?returnToBooking=true";
            }
        }
        return "redirect:/customer/pets";
    }

    @PostMapping("/{id}/update")
    public String updatePet(
            @PathVariable Long id,
            @Valid @ModelAttribute PetRequest petRequest,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage", bindingResult.getAllErrors().getFirst().getDefaultMessage());
            return "redirect:/customer/pets";
        }

        try {
            petService.updatePet(id, currentUser.requireUserId(), petRequest);
            redirectAttributes.addFlashAttribute("successMessage", "Đã cập nhật thông tin thú cưng '" + petRequest.getName() + "'.");
        } catch (AccessDeniedBusinessException ex) {
            throw ex;
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/customer/pets";
    }

    @PostMapping("/{id}/delete")
    public String deletePet(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            petService.softDeletePet(id, currentUser.requireUserId());
            redirectAttributes.addFlashAttribute("successMessage", "Đã xóa thú cưng khỏi danh sách hoạt động.");
        } catch (AccessDeniedBusinessException ex) {
            throw ex;
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/customer/pets";
    }
}

