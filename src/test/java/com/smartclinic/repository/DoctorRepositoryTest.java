package com.smartclinic.repository;

import com.smartclinic.entity.Doctor;
import com.smartclinic.entity.DoctorAvailability;
import com.smartclinic.entity.Role;
import com.smartclinic.entity.Speciality;
import com.smartclinic.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DataJpaTest
class DoctorRepositoryTest {

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private SpecialityRepository specialityRepository;
    @Autowired
    private DoctorRepository doctorRepository;
    @Autowired
    private DoctorAvailabilityRepository doctorAvailabilityRepository;

    private LocalDate availableDate;

    @BeforeEach
    void setUp() {
        Speciality cardiology = new Speciality();
        cardiology.setName("Cardiology");
        specialityRepository.save(cardiology);

        User user = new User();
        user.setEmail("ananya.rao@smartclinic.local");
        user.setPasswordHash("$2a$10$abcdefghijklmnopqrstuv");
        user.setRole(Role.DOCTOR);
        userRepository.save(user);

        Doctor doctor = new Doctor();
        doctor.setUser(user);
        doctor.setName("Dr. Ananya Rao");
        doctor.setEmail(user.getEmail());
        doctor.setPhone("9876500001");
        doctor.setSpeciality(cardiology);
        doctor.getAvailabilityTimes().add(LocalTime.of(9, 0));
        doctorRepository.save(doctor);

        availableDate = LocalDate.now().plusDays(5);
        DoctorAvailability availability = new DoctorAvailability();
        availability.setDoctor(doctor);
        availability.setAvailableDate(availableDate);
        availability.setStartTime(LocalTime.of(9, 0));
        availability.setEndTime(LocalTime.of(12, 0));
        doctorAvailabilityRepository.save(availability);
    }

    @Test
    void findByNameAndSpeciality() {
        assertEquals(1, doctorRepository.findByNameContainingIgnoreCase("ananya").size());
        assertEquals(1, doctorRepository.findBySpeciality_NameIgnoreCase("cardiology").size());
    }

    @Test
    void findActiveByAvailableDate() {
        List<Doctor> doctors = doctorRepository.findActiveByAvailableDate(availableDate);
        assertEquals(1, doctors.size());
    }
}
