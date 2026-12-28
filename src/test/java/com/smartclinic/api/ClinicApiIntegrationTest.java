package com.smartclinic.api;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartclinic.entity.Appointment;
import com.smartclinic.entity.AppointmentStatus;
import com.smartclinic.entity.Doctor;
import com.smartclinic.entity.Patient;
import com.smartclinic.entity.Role;
import com.smartclinic.entity.Speciality;
import com.smartclinic.entity.User;
import com.smartclinic.repository.AppointmentRepository;
import com.smartclinic.repository.DoctorRepository;
import com.smartclinic.repository.PatientRepository;
import com.smartclinic.repository.PrescriptionRepository;
import com.smartclinic.repository.SpecialityRepository;
import com.smartclinic.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.hasKey;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ClinicApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private PatientRepository patientRepository;
    @Autowired
    private DoctorRepository doctorRepository;
    @Autowired
    private SpecialityRepository specialityRepository;
    @Autowired
    private AppointmentRepository appointmentRepository;
    @Autowired
    private PrescriptionRepository prescriptionRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;

    private Speciality cardiology;
    private Doctor doctor;
    private Doctor otherDoctor;
    private Patient patient;
    private Patient otherPatient;
    private LocalDateTime slot;

    @BeforeEach
    void setUp() {
        prescriptionRepository.deleteAll();
        appointmentRepository.deleteAll();
        doctorRepository.deleteAll();
        patientRepository.deleteAll();
        specialityRepository.deleteAll();
        userRepository.deleteAll();

        cardiology = new Speciality();
        cardiology.setName("Cardiology");
        specialityRepository.save(cardiology);

        createUser("admin@smartclinic.local", Role.ADMIN);
        doctor = createDoctor("ananya.rao@smartclinic.local", "Dr. Ananya Rao", "9876500001");
        otherDoctor = createDoctor("rahul.mehta@smartclinic.local", "Dr. Rahul Mehta", "9876500002");
        patient = createPatient("meera.kapoor@smartclinic.local", "Meera Kapoor", "9123400001");
        otherPatient = createPatient("arjun.singh@smartclinic.local", "Arjun Singh", "9123400002");

        slot = LocalDateTime.now().plusDays(4).withHour(9).withMinute(0).withSecond(0).withNano(0);
        doctor.getAvailabilityTimes().add(LocalTime.of(9, 0));
        doctor.getAvailabilityTimes().add(LocalTime.of(9, 15));
        doctor.getAvailabilityTimes().add(LocalTime.of(9, 30));
        doctorRepository.save(doctor);
        otherDoctor.getAvailabilityTimes().add(LocalTime.of(9, 0));
        doctorRepository.save(otherDoctor);
    }

    @Test
    void registerLoginAndHidePasswordHash() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Fatima Khan",
                                  "email": "fatima.khan@smartclinic.local",
                                  "password": "Password123!",
                                  "phone": "9123400003"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.role").value("PATIENT"))
                .andExpect(jsonPath("$", not(hasKey("password"))))
                .andExpect(jsonPath("$", not(hasKey("passwordHash"))));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"fatima.khan@smartclinic.local","password":"Password123!"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$", not(hasKey("passwordHash"))));
    }

    @Test
    void duplicateEmailRegistrationIsRejected() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Meera Kapoor",
                                  "email": "meera.kapoor@smartclinic.local",
                                  "password": "Password123!",
                                  "phone": "9123400099"
                                }
                                """))
                .andExpect(status().isConflict());
    }

    @Test
    void invalidPasswordIsRejected() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"meera.kapoor@smartclinic.local","password":"wrong-password"}
                                """))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void patientCannotRegisterAsAdmin() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Fake Admin",
                                  "email": "fake.admin@smartclinic.local",
                                  "password": "Password123!",
                                  "phone": "9123400088",
                                  "role": "ADMIN"
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void unauthenticatedRequestsAreRejected() throws Exception {
        mockMvc.perform(get("/api/appointments"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void patientCannotCreateDoctor() throws Exception {
        String token = login("meera.kapoor@smartclinic.local");
        mockMvc.perform(post("/api/doctors")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(doctorJson("new.doctor@smartclinic.local")))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminCanCreateDoctor() throws Exception {
        String token = login("admin@smartclinic.local");
        mockMvc.perform(post("/api/doctors")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(doctorJson("new.doctor@smartclinic.local")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("new.doctor@smartclinic.local"));
    }

    @Test
    void patientCannotReadAnotherPatient() throws Exception {
        String token = login("meera.kapoor@smartclinic.local");
        mockMvc.perform(get("/api/patients/" + otherPatient.getId())
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    @Test
    void doctorCannotReadAnotherDoctorsAppointments() throws Exception {
        String token = login("ananya.rao@smartclinic.local");
        mockMvc.perform(get("/api/appointments/doctor/" + otherDoctor.getId())
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    @Test
    void bookingPastDateIsRejected() throws Exception {
        String token = login("meera.kapoor@smartclinic.local");
        mockMvc.perform(post("/api/appointments")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(appointmentJson(doctor.getId(), LocalDateTime.now().minusDays(1))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void bookingOverlapCancelAndBackToBackFlow() throws Exception {
        String patientToken = login("meera.kapoor@smartclinic.local");
        MvcResult booked = mockMvc.perform(post("/api/appointments")
                        .header("Authorization", "Bearer " + patientToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(appointmentJson(doctor.getId(), slot)))
                .andExpect(status().isCreated())
                .andReturn();
        long appointmentId = objectMapper.readTree(booked.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(post("/api/appointments")
                        .header("Authorization", "Bearer " + patientToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(appointmentJson(doctor.getId(), slot.plusMinutes(15))))
                .andExpect(status().isConflict());

        mockMvc.perform(post("/api/appointments")
                        .header("Authorization", "Bearer " + patientToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(appointmentJson(doctor.getId(), slot.plusMinutes(30))))
                .andExpect(status().isCreated());

        mockMvc.perform(put("/api/appointments/" + appointmentId + "/cancel")
                        .header("Authorization", "Bearer " + patientToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));

        mockMvc.perform(post("/api/appointments")
                        .header("Authorization", "Bearer " + patientToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(appointmentJson(doctor.getId(), slot)))
                .andExpect(status().isCreated());
    }

    @Test
    void invalidStatusTransitionIsRejected() throws Exception {
        Appointment appointment = new Appointment();
        appointment.setDoctor(doctor);
        appointment.setPatient(patient);
        appointment.setAppointmentTime(slot);
        appointment.setStatus(AppointmentStatus.CANCELLED);
        appointmentRepository.save(appointment);

        String doctorToken = login("ananya.rao@smartclinic.local");
        mockMvc.perform(put("/api/appointments/" + appointment.getId() + "/status")
                        .header("Authorization", "Bearer " + doctorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"COMPLETED\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void prescriptionMustMatchAppointmentAndUnauthorizedAccessIsRejected() throws Exception {
        Appointment appointment = new Appointment();
        appointment.setDoctor(doctor);
        appointment.setPatient(patient);
        appointment.setAppointmentTime(slot);
        appointment.setStatus(AppointmentStatus.SCHEDULED);
        appointmentRepository.save(appointment);

        String doctorToken = login("ananya.rao@smartclinic.local");
        mockMvc.perform(post("/api/prescriptions")
                        .header("Authorization", "Bearer " + doctorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "appointmentId": %d,
                                  "doctorId": %d,
                                  "patientId": %d,
                                  "medication": "Atorvastatin",
                                  "dosage": "10 mg",
                                  "instructions": "Take at night"
                                }
                                """.formatted(appointment.getId(), otherDoctor.getId(), patient.getId())))
                .andExpect(status().isBadRequest());

        MvcResult created = mockMvc.perform(post("/api/prescriptions")
                        .header("Authorization", "Bearer " + doctorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "appointmentId": %d,
                                  "medication": "Atorvastatin",
                                  "dosage": "10 mg",
                                  "instructions": "Take at night"
                                }
                                """.formatted(appointment.getId())))
                .andExpect(status().isCreated())
                .andReturn();
        long prescriptionId = objectMapper.readTree(created.getResponse().getContentAsString()).get("id").asLong();

        String otherPatientToken = login("arjun.singh@smartclinic.local");
        mockMvc.perform(get("/api/prescriptions/" + prescriptionId)
                        .header("Authorization", "Bearer " + otherPatientToken))
                .andExpect(status().isForbidden());
    }

    private String login(String email) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"password\":\"Password123!\"}"))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode body = objectMapper.readTree(result.getResponse().getContentAsString());
        return body.get("token").asText();
    }

    private String appointmentJson(Long doctorId, LocalDateTime time) {
        return """
                {"doctorId": %d, "appointmentTime": "%s", "reason": "Consultation"}
                """.formatted(doctorId, time.toString());
    }

    private String doctorJson(String email) {
        return """
                {
                  "name": "Dr. New Doctor",
                  "email": "%s",
                  "password": "Password123!",
                  "phone": "9876500099",
                  "specialityId": %d,
                  "availabilityTimes": ["09:00:00"]
                }
                """.formatted(email, cardiology.getId());
    }

    private User createUser(String email, Role role) {
        User user = new User();
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode("Password123!"));
        user.setRole(role);
        return userRepository.save(user);
    }

    private Doctor createDoctor(String email, String name, String phone) {
        User user = createUser(email, Role.DOCTOR);
        Doctor created = new Doctor();
        created.setUser(user);
        created.setName(name);
        created.setEmail(email);
        created.setPhone(phone);
        created.setSpeciality(cardiology);
        return doctorRepository.save(created);
    }

    private Patient createPatient(String email, String name, String phone) {
        User user = createUser(email, Role.PATIENT);
        Patient created = new Patient();
        created.setUser(user);
        created.setName(name);
        created.setEmail(email);
        created.setPhone(phone);
        created.setDateOfBirth(LocalDate.of(1990, 1, 1));
        return patientRepository.save(created);
    }
}
