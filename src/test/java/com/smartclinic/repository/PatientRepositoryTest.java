package com.smartclinic.repository;

import com.smartclinic.entity.Patient;
import com.smartclinic.entity.Role;
import com.smartclinic.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
class PatientRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PatientRepository patientRepository;

    private Patient savedPatient;

    @BeforeEach
    void setUp() {
        User user = new User();
        user.setEmail("meera.kapoor@smartclinic.local");
        user.setPasswordHash("$2a$10$abcdefghijklmnopqrstuv");
        user.setRole(Role.PATIENT);
        userRepository.save(user);

        Patient patient = new Patient();
        patient.setUser(user);
        patient.setName("Meera Kapoor");
        patient.setEmail("meera.kapoor@smartclinic.local");
        patient.setPhone("9123400001");
        patient.setDateOfBirth(LocalDate.of(1992, 4, 18));
        savedPatient = patientRepository.save(patient);
    }

    @Test
    void findByEmailReturnsPatient() {
        Optional<Patient> found = patientRepository.findByEmail("meera.kapoor@smartclinic.local");
        assertTrue(found.isPresent());
        assertEquals(savedPatient.getId(), found.get().getId());
    }

    @Test
    void findByEmailOrPhoneMatchesEitherValue() {
        Optional<Patient> byEmail = patientRepository.findByEmailOrPhone("meera.kapoor@smartclinic.local", "000");
        Optional<Patient> byPhone = patientRepository.findByEmailOrPhone("missing@smartclinic.local", "9123400001");
        assertTrue(byEmail.isPresent());
        assertTrue(byPhone.isPresent());
    }
}
