package com.cuncung.dto.response;

import com.cuncung.entity.DoctorProfile;

/**
 * DTO JSON tóm tắt Bác sĩ thú y cho RESTful API.
 */
public record DoctorSummaryResponse(
        Long id,
        String fullName,
        String specialization,
        String licenseNumber,
        Integer yearsOfExperience,
        String bio,
        boolean acceptingAppointments) {

    public static DoctorSummaryResponse from(DoctorProfile d) {
        return new DoctorSummaryResponse(
                d.getId(),
                d.getUser() != null ? d.getUser().getFullName() : null,
                d.getSpecialization(),
                d.getLicenseNumber(),
                d.getYearsOfExperience(),
                d.getBio(),
                d.isAcceptingAppointments());
    }
}
