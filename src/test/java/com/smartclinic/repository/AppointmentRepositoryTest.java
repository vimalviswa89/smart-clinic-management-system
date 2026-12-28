package com.smartclinic.repository;

import com.smartclinic.entity.Appointment;
import com.smartclinic.entity.AppointmentStatus;
import com.smartclinic.entity.Doctor;
import com.smartclinic.entity.Patient;
import com.smartclinic.entity.Role;
import com.smartclinic.entity.Speciality;
import com.smartclinic.entity.User;
import com.smartclinic.util.AppointmentRules;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
class AppointmentRepositoryTest {

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private SpecialityRepository specialityRepository;
    @Autowired
    private DoctorRepository doctorRepository;
    @Autowired
    private PatientRepository patientRepository;
    @Autowired
    private AppointmentRepository appointmentRepository;

    private Doctor doctor;
    private Patient patient;
    private Appointment appointment;
    private LocalDateTime slot;

    @BeforeEach
    void setUp() {
        Speciality speciality = new Speciality();
        speciality.setName("Cardiology");
        specialityRepository.save(speciality);

        User doctorUser = user("ananya.rao@smartclinic.local", Role.DOCTOR);
        User patientUser = user("meera.kapoor@smartclinic.local", Role.PATIENT);

        doctor = new Doctor();
        doctor.setUser(doctorUser);
        doctor.setName("Dr. Ananya Rao");
        doctor.setEmail(doctorUser.getEmail());
        doctor.setPhone("9876500001");
        doctor.setSpeciality(speciality);
        doctorRepository.save(doctor);

        patient = new Patient();
        patient.setUser(patientUser);
        patient.setName("Meera Kapoor");
        patient.setEmail(patientUser.getEmail());
        patient.setPhone("9123400001");
        patient.setDateOfBirth(LocalDate.of(1992, 4, 18));
        patientRepository.save(patient);

        slot = LocalDateTime.now().plusDays(3).withHour(9).withMinute(0).withSecond(0).withNano(0);

        appointment = new Appointment();
        appointment.setDoctor(doctor);
        appointment.setPatient(patient);
        appointment.setAppointmentTime(slot);
        appointment.setStatus(AppointmentStatus.SCHEDULED);
        appointment.setReason("Follow-up");
        appointmentRepository.save(appointment);
    }

    @Test
    void findByDoctorReturnsAppointments() {
        List<Appointment> appointments = appointmentRepository.findByDoctorIdOrderByAppointmentTimeAsc(doctor.getId());
        assertEquals(1, appointments.size());
    }

    @Test
    void findByDoctorAndDateReturnsAppointmentsOnThatDay() {
        LocalDate date = slot.toLocalDate();
        List<Appointment> appointments = appointmentRepository.findByDoctorIdAndAppointmentDate(
                doctor.getId(),
                date.atStartOfDay(),
                date.plusDays(1).atStartOfDay()
        );
        assertEquals(1, appointments.size());
        assertEquals(LocalTime.of(9, 0), appointments.get(0).getAppointmentTime().toLocalTime());
    }

    @Test
    void conflictCheckDetectsExistingSlot() {
        assertTrue(appointmentRepository.existsActiveConflict(doctor.getId(), slot));
    }

    @Test
    void cancelledSlotCanBeBookedAgain() {
        appointment.setStatus(AppointmentStatus.CANCELLED);
        appointmentRepository.save(appointment);

        assertFalse(appointmentRepository.existsActiveConflict(doctor.getId(), slot));

        Appointment replacement = new Appointment();
        replacement.setDoctor(doctor);
        replacement.setPatient(patient);
        replacement.setAppointmentTime(slot);
        replacement.setStatus(AppointmentStatus.SCHEDULED);
        replacement.setReason("Rebooked after cancellation");
        appointmentRepository.save(replacement);

        assertTrue(appointmentRepository.existsActiveConflict(doctor.getId(), slot));
        assertEquals(2, appointmentRepository.findByDoctorIdOrderByAppointmentTimeAsc(doctor.getId()).size());
    }

    @Test
    void overlapQueryTreatsBackToBackSlotsAsFree() {
        List<Appointment> overlapping = appointmentRepository.findActiveOverlapping(
                doctor.getId(),
                AppointmentRules.overlapWindowStart(slot.plusMinutes(30)),
                AppointmentRules.overlapWindowEnd(slot.plusMinutes(30))
        );
        assertTrue(overlapping.isEmpty());
    }

    @Test
    void overlapQueryDetectsPartialOverlap() {
        List<Appointment> overlapping = appointmentRepository.findActiveOverlapping(
                doctor.getId(),
                AppointmentRules.overlapWindowStart(slot.plusMinutes(15)),
                AppointmentRules.overlapWindowEnd(slot.plusMinutes(15))
        );
        assertEquals(1, overlapping.size());
    }

    @Test
    void historicalAppointmentCanBeUpdated() {
        appointment.setAppointmentTime(LocalDateTime.now().minusDays(2));
        appointment.setStatus(AppointmentStatus.COMPLETED);
        Appointment saved = appointmentRepository.save(appointment);
        assertEquals(AppointmentStatus.COMPLETED, saved.getStatus());
    }

    private User user(String email, Role role) {
        User user = new User();
        user.setEmail(email);
        user.setPasswordHash("$2a$10$abcdefghijklmnopqrstuv");
        user.setRole(role);
        return userRepository.save(user);
    }
}
