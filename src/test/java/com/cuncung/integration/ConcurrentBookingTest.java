package com.cuncung.integration;

import static org.assertj.core.api.Assertions.assertThat;

import com.cuncung.dto.request.BookingRequest;
import com.cuncung.entity.Appointment;
import com.cuncung.entity.DoctorProfile;
import com.cuncung.entity.Pet;
import com.cuncung.entity.ServiceItem;
import com.cuncung.entity.enums.ServiceType;
import com.cuncung.exception.BookingConflictException;
import com.cuncung.repository.AppointmentRepository;
import com.cuncung.repository.DoctorProfileRepository;
import com.cuncung.repository.PetRepository;
import com.cuncung.repository.ServiceItemRepository;
import com.cuncung.service.AppointmentService;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Kiểm thử tích hợp đa luồng (Concurrency Integration Test) trên SQL Server thực:
 * Xác minh cơ chế Khóa bi quan PESSIMISTIC_WRITE (UPDLOCK, ROWLOCK):
 * 1. Nhiều luồng cùng đặt 1 khung giờ của cùng 1 Bác sĩ -> chỉ duy nhất 1 người thành công.
 * 2. Nhiều luồng cùng đặt 1 khung giờ Spa Grooming (capacity = 2) -> tối đa 2 người thành công.
 */
@SpringBootTest
class ConcurrentBookingTest {

    @Autowired
    private AppointmentService appointmentService;

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private DoctorProfileRepository doctorProfileRepository;

    @Autowired
    private ServiceItemRepository serviceItemRepository;

    @Autowired
    private PetRepository petRepository;

    @Autowired
    private Clock clock;

    @Test
    @DisplayName("Chống Double Booking Bác sĩ: 4 luồng cùng đặt cùng Bác sĩ & khung giờ -> chỉ 1 thành công")
    void concurrentVetBookingAllowsOnlyOneSuccess() throws InterruptedException {
        DoctorProfile doctor = doctorProfileRepository.findAllByOrderByIdAsc().get(0);
        ServiceItem vetService = serviceItemRepository
                .findByServiceTypeAndActiveTrueOrderByPriceAsc(ServiceType.VET_EXAM)
                .get(0);

        List<Pet> testPets = petRepository.findAll().stream()
                .filter(p -> !p.isDeleted())
                .limit(4)
                .toList();
        assertThat(testPets.size()).isGreaterThanOrEqualTo(2);

        LocalDate bookingDate = LocalDate.now(clock).plusDays(15);
        LocalTime slotTime = LocalTime.of(10, 0);

        int threadCount = testPets.size();
        ExecutorService pool = Executors.newFixedThreadPool(threadCount);
        CountDownLatch readyLatch = new CountDownLatch(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);

        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger conflictCount = new AtomicInteger(0);
        List<Long> createdIds = Collections.synchronizedList(new ArrayList<>());
        List<Throwable> unexpectedErrors = Collections.synchronizedList(new ArrayList<>());

        try {
            for (Pet pet : testPets) {
                pool.submit(() -> {
                    readyLatch.countDown();
                    try {
                        startLatch.await();
                        BookingRequest req = new BookingRequest();
                        req.setServiceId(vetService.getId());
                        req.setDoctorId(doctor.getId());
                        req.setPetId(pet.getId());
                        req.setBookingDate(bookingDate);
                        req.setStartTime(slotTime);

                        Appointment created = appointmentService.bookByCustomer(pet.getOwner().getId(), req);
                        createdIds.add(created.getId());
                        successCount.incrementAndGet();
                    } catch (BookingConflictException ex) {
                        conflictCount.incrementAndGet();
                    } catch (Throwable t) {
                        unexpectedErrors.add(t);
                    }
                });
            }

            readyLatch.await(10, TimeUnit.SECONDS);
            startLatch.countDown();
            pool.shutdown();
            pool.awaitTermination(30, TimeUnit.SECONDS);

            assertThat(unexpectedErrors).isEmpty();
            assertThat(successCount.get()).isEqualTo(1);
            assertThat(conflictCount.get()).isEqualTo(threadCount - 1);
        } finally {
            createdIds.forEach(appointmentRepository::deleteById);
        }
    }

    @Test
    @DisplayName("Kiểm soát công suất Spa Grooming (capacity = 2): 4 luồng cùng đặt 1 khung giờ -> đúng 2 thành công")
    void concurrentGroomingBookingRespectsResourceCapacity() throws InterruptedException {
        ServiceItem groomingService = serviceItemRepository
                .findByServiceTypeAndActiveTrueOrderByPriceAsc(ServiceType.GROOMING)
                .get(0);

        List<Pet> testPets = petRepository.findAll().stream()
                .filter(p -> !p.isDeleted())
                .limit(4)
                .toList();
        assertThat(testPets.size()).isGreaterThanOrEqualTo(3);

        LocalDate bookingDate = LocalDate.now(clock).plusDays(16);
        LocalTime slotTime = LocalTime.of(15, 0);

        int threadCount = testPets.size();
        ExecutorService pool = Executors.newFixedThreadPool(threadCount);
        CountDownLatch readyLatch = new CountDownLatch(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);

        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger conflictCount = new AtomicInteger(0);
        List<Long> createdIds = Collections.synchronizedList(new ArrayList<>());
        List<Throwable> unexpectedErrors = Collections.synchronizedList(new ArrayList<>());

        try {
            for (Pet pet : testPets) {
                pool.submit(() -> {
                    readyLatch.countDown();
                    try {
                        startLatch.await();
                        BookingRequest req = new BookingRequest();
                        req.setServiceId(groomingService.getId());
                        req.setPetId(pet.getId());
                        req.setBookingDate(bookingDate);
                        req.setStartTime(slotTime);

                        Appointment created = appointmentService.bookByCustomer(pet.getOwner().getId(), req);
                        createdIds.add(created.getId());
                        successCount.incrementAndGet();
                    } catch (BookingConflictException ex) {
                        conflictCount.incrementAndGet();
                    } catch (Throwable t) {
                        unexpectedErrors.add(t);
                    }
                });
            }

            readyLatch.await(10, TimeUnit.SECONDS);
            startLatch.countDown();
            pool.shutdown();
            pool.awaitTermination(30, TimeUnit.SECONDS);

            assertThat(unexpectedErrors).isEmpty();
            assertThat(successCount.get()).isEqualTo(groomingService.getResource().getCapacity());
            assertThat(conflictCount.get()).isEqualTo(threadCount - groomingService.getResource().getCapacity());
        } finally {
            createdIds.forEach(appointmentRepository::deleteById);
        }
    }
}

