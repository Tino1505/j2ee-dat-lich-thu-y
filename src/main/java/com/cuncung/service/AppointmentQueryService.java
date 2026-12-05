package com.cuncung.service;

import com.cuncung.entity.Appointment;
import com.cuncung.entity.MedicalRecord;
import com.cuncung.entity.enums.AppointmentStatus;
import com.cuncung.entity.enums.ServiceType;
import com.cuncung.repository.AppointmentRepository;
import com.cuncung.repository.MedicalRecordRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Dịch vụ truy vấn Tìm kiếm, Sắp xếp và Phân trang phía Database (Spring Data JPA Pageable)
 * cho Lịch khám (Customer, Doctor, Admin) và Hồ sơ bệnh án (Admin).
 * Tự động chuẩn hóa page âm / vượt giới hạn, clamp pageSize (1..50) và whitelist cột sắp xếp.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AppointmentQueryService {

    public static final int DEFAULT_PAGE_SIZE = 10;
    public static final int MAX_PAGE_SIZE = 50;

    private static final List<AppointmentStatus> UPCOMING_STATUSES =
            List.of(AppointmentStatus.PENDING, AppointmentStatus.CONFIRMED);
    private static final List<AppointmentStatus> COMPLETED_STATUSES =
            List.of(AppointmentStatus.COMPLETED);
    private static final List<AppointmentStatus> CANCELLED_STATUSES =
            List.of(AppointmentStatus.CANCELLED, AppointmentStatus.NO_SHOW);

    private final AppointmentRepository appointmentRepository;
    private final MedicalRecordRepository medicalRecordRepository;

    public Page<Appointment> searchCustomerAppointments(
            Long customerId,
            String filter,
            String keyword,
            String sortBy,
            String sortDir,
            int page,
            int size) {

        String normalizedFilter = filter != null && !filter.isBlank() ? filter.trim().toLowerCase() : "all";
        boolean filterByStatus = true;
        List<AppointmentStatus> statuses;
        switch (normalizedFilter) {
            case "upcoming" -> statuses = UPCOMING_STATUSES;
            case "completed" -> statuses = COMPLETED_STATUSES;
            case "cancelled" -> statuses = CANCELLED_STATUSES;
            default -> {
                filterByStatus = false;
                statuses = List.of(AppointmentStatus.PENDING); // placeholder khi filterByStatus = false
            }
        }

        String trimmedKeyword = normalizeBlankToNull(keyword);
        int safeSize = clampPageSize(size);
        int safePage = Math.max(0, page);
        Sort sort = buildAppointmentSort(sortBy, sortDir);

        Page<Appointment> result = appointmentRepository.searchCustomerAppointments(
                customerId, filterByStatus, statuses, trimmedKeyword, PageRequest.of(safePage, safeSize, sort));
        if (result.getTotalPages() > 0 && safePage >= result.getTotalPages()) {
            result = appointmentRepository.searchCustomerAppointments(
                    customerId, filterByStatus, statuses, trimmedKeyword,
                    PageRequest.of(result.getTotalPages() - 1, safeSize, sort));
        }
        return result;
    }

    public CustomerAppointmentCounts getCustomerCounts(Long customerId) {
        long total = appointmentRepository.countByCustomer_Id(customerId);
        long upcoming = appointmentRepository.countByCustomer_IdAndStatusIn(customerId, UPCOMING_STATUSES);
        long completed = appointmentRepository.countByCustomer_IdAndStatusIn(customerId, COMPLETED_STATUSES);
        long cancelled = appointmentRepository.countByCustomer_IdAndStatusIn(customerId, CANCELLED_STATUSES);
        return new CustomerAppointmentCounts(total, upcoming, completed, cancelled);
    }

    public Page<Appointment> searchDoctorAppointments(
            Long doctorId,
            AppointmentStatus statusFilter,
            LocalDate fromDate,
            LocalDate toDate,
            String keyword,
            String sortBy,
            String sortDir,
            int page,
            int size) {

        LocalDate effectiveFrom = fromDate;
        LocalDate effectiveTo = toDate;
        if (effectiveFrom != null && effectiveTo != null && effectiveFrom.isAfter(effectiveTo)) {
            LocalDate tmp = effectiveFrom;
            effectiveFrom = effectiveTo;
            effectiveTo = tmp;
        }

        LocalDateTime fromDateTime = effectiveFrom != null ? effectiveFrom.atStartOfDay() : null;
        LocalDateTime toDateTime = effectiveTo != null ? effectiveTo.plusDays(1).atStartOfDay() : null;
        String trimmedKeyword = normalizeBlankToNull(keyword);
        int safeSize = clampPageSize(size);
        int safePage = Math.max(0, page);
        Sort sort = buildAppointmentSort(sortBy, sortDir);

        Page<Appointment> result = appointmentRepository.searchDoctorAppointments(
                doctorId, statusFilter, fromDateTime, toDateTime, trimmedKeyword, PageRequest.of(safePage, safeSize, sort));
        if (result.getTotalPages() > 0 && safePage >= result.getTotalPages()) {
            result = appointmentRepository.searchDoctorAppointments(
                    doctorId, statusFilter, fromDateTime, toDateTime, trimmedKeyword,
                    PageRequest.of(result.getTotalPages() - 1, safeSize, sort));
        }
        return result;
    }

    public DoctorAppointmentCounts getDoctorCounts(Long doctorId, LocalDate today) {
        long total = appointmentRepository.countByDoctor_Id(doctorId);
        long todayCount = appointmentRepository.countByDoctor_IdAndStartAtGreaterThanEqualAndStartAtLessThan(
                doctorId, today.atStartOfDay(), today.plusDays(1).atStartOfDay());
        long pending = appointmentRepository.countByDoctor_IdAndStatus(doctorId, AppointmentStatus.PENDING);
        long confirmed = appointmentRepository.countByDoctor_IdAndStatus(doctorId, AppointmentStatus.CONFIRMED);
        return new DoctorAppointmentCounts(total, todayCount, pending, confirmed);
    }

    public Page<Appointment> searchAdminAppointments(
            AppointmentStatus statusFilter,
            ServiceType typeFilter,
            Long doctorId,
            LocalDate dateFilter,
            String keyword,
            String sortBy,
            String sortDir,
            int page,
            int size) {

        LocalDateTime dayStart = dateFilter != null ? dateFilter.atStartOfDay() : null;
        LocalDateTime dayEnd = dateFilter != null ? dateFilter.plusDays(1).atStartOfDay() : null;
        String trimmedKeyword = normalizeBlankToNull(keyword);
        int safeSize = clampPageSize(size);
        int safePage = Math.max(0, page);
        Sort sort = buildAppointmentSort(sortBy, sortDir);

        Page<Appointment> result = appointmentRepository.searchAdminAppointments(
                statusFilter, typeFilter, doctorId, dayStart, dayEnd, trimmedKeyword,
                PageRequest.of(safePage, safeSize, sort));
        if (result.getTotalPages() > 0 && safePage >= result.getTotalPages()) {
            result = appointmentRepository.searchAdminAppointments(
                    statusFilter, typeFilter, doctorId, dayStart, dayEnd, trimmedKeyword,
                    PageRequest.of(result.getTotalPages() - 1, safeSize, sort));
        }
        return result;
    }

    public AdminAppointmentCounts getAdminCounts() {
        long total = appointmentRepository.count();
        long vet = appointmentRepository.countByService_ServiceType(ServiceType.VET_EXAM);
        long grooming = appointmentRepository.countByService_ServiceType(ServiceType.GROOMING);
        long pending = appointmentRepository.countByStatus(AppointmentStatus.PENDING);
        return new AdminAppointmentCounts(total, vet, grooming, pending);
    }

    public Page<MedicalRecord> searchAdminMedicalRecords(
            String keyword,
            String sortBy,
            String sortDir,
            int page,
            int size) {

        String trimmedKeyword = normalizeBlankToNull(keyword);
        int safeSize = clampPageSize(size);
        int safePage = Math.max(0, page);
        Sort.Direction direction = "asc".equalsIgnoreCase(sortDir) ? Sort.Direction.ASC : Sort.Direction.DESC;
        String sortProp = switch (sortBy != null ? sortBy : "createdAt") {
            case "code" -> "code";
            case "followUpDate" -> "followUpDate";
            default -> "createdAt";
        };
        Sort sort = Sort.by(direction, sortProp).and(Sort.by(Sort.Direction.DESC, "id"));
        Pageable pageable = PageRequest.of(safePage, safeSize, sort);

        Page<MedicalRecord> result = medicalRecordRepository.searchAdminMedicalRecords(trimmedKeyword, pageable);
        if (result.getTotalPages() > 0 && safePage >= result.getTotalPages()) {
            result = medicalRecordRepository.searchAdminMedicalRecords(
                    trimmedKeyword, PageRequest.of(result.getTotalPages() - 1, safeSize, sort));
        }
        return result;
    }

    private Sort buildAppointmentSort(String sortBy, String sortDir) {
        Sort.Direction direction = "asc".equalsIgnoreCase(sortDir) ? Sort.Direction.ASC : Sort.Direction.DESC;
        String property = switch (sortBy != null ? sortBy : "startAt") {
            case "price" -> "price";
            case "createdAt" -> "createdAt";
            case "status" -> "status";
            default -> "startAt";
        };
        return Sort.by(direction, property).and(Sort.by(Sort.Direction.DESC, "id"));
    }

    private int clampPageSize(int size) {
        if (size <= 0) {
            return DEFAULT_PAGE_SIZE;
        }
        return Math.min(size, MAX_PAGE_SIZE);
    }

    private String normalizeBlankToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    public record CustomerAppointmentCounts(long total, long upcoming, long completed, long cancelled) {}

    public record DoctorAppointmentCounts(long total, long today, long pending, long confirmed) {}

    public record AdminAppointmentCounts(long total, long vet, long grooming, long pending) {}
}
