package com.smartclinic.entity;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EntityValidationTest {

    private static Validator validator;

    @BeforeAll
    static void setUpValidator() {
        validator = Validation.buildDefaultValidatorFactory().getValidator();
    }

    @Test
    void doctorRequiresNameEmailAndPhone() {
        Doctor doctor = new Doctor();
        Set<ConstraintViolation<Doctor>> violations = validator.validate(doctor);
        assertFalse(violations.isEmpty());
    }

    @Test
    void patientEmailMustBeValid() {
        Patient patient = new Patient();
        patient.setName("Meera Kapoor");
        patient.setEmail("not-an-email");
        patient.setPhone("9123400001");
        Set<ConstraintViolation<Patient>> violations = validator.validate(patient);
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("email")));
    }

    @Test
    void historicalAppointmentTimeIsValidOnTheEntity() {
        Appointment appointment = new Appointment();
        appointment.setAppointmentTime(LocalDateTime.now().minusDays(1));
        appointment.setStatus(AppointmentStatus.COMPLETED);
        Set<ConstraintViolation<Appointment>> violations = validator.validate(appointment);
        assertTrue(violations.stream().noneMatch(v -> v.getPropertyPath().toString().equals("appointmentTime")));
    }

    @Test
    void appointmentTimeIsStillRequired() {
        Appointment appointment = new Appointment();
        appointment.setStatus(AppointmentStatus.SCHEDULED);
        Set<ConstraintViolation<Appointment>> violations = validator.validate(appointment);
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("appointmentTime")));
    }

    @Test
    void userRequiresHashedPasswordField() {
        User user = new User();
        user.setEmail("admin@smartclinic.local");
        user.setRole(Role.ADMIN);
        Set<ConstraintViolation<User>> violations = validator.validate(user);
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("passwordHash")));
    }
}
