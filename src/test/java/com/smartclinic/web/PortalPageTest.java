package com.smartclinic.web;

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
import com.smartclinic.security.TokenService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest
@AutoConfigureMockMvc
class PortalPageTest {

    @Autowired
    private MockMvc mockMvc;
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
    @Autowired
    private TokenService tokenService;

    private Long doctorId;
    private Long patientId;

    @BeforeEach
    void setUp() {
        prescriptionRepository.deleteAll();
        appointmentRepository.deleteAll();
        doctorRepository.deleteAll();
        patientRepository.deleteAll();
        specialityRepository.deleteAll();
        userRepository.deleteAll();

        createUser("admin@smartclinic.local", Role.ADMIN);

        User doctorUser = createUser("doctor@smartclinic.local", Role.DOCTOR);
        Speciality speciality = new Speciality();
        speciality.setName("Cardiology");
        specialityRepository.save(speciality);
        Doctor doctor = new Doctor();
        doctor.setUser(doctorUser);
        doctor.setName("Dr. Test");
        doctor.setEmail("doctor@smartclinic.local");
        doctor.setPhone("9876500001");
        doctor.setSpeciality(speciality);
        doctorId = doctorRepository.save(doctor).getId();

        User patientUser = createUser("patient@smartclinic.local", Role.PATIENT);
        Patient patient = new Patient();
        patient.setUser(patientUser);
        patient.setName("Test Patient");
        patient.setEmail("patient@smartclinic.local");
        patient.setPhone("9123400001");
        patient.setDateOfBirth(LocalDate.of(1990, 1, 1));
        patientId = patientRepository.save(patient).getId();
    }

    @Test
    void publicPagesAreAccessible() throws Exception {
        mockMvc.perform(get("/")).andExpect(status().isOk()).andExpect(view().name("index"));
        mockMvc.perform(get("/login")).andExpect(status().isOk()).andExpect(view().name("login"));
        mockMvc.perform(get("/register")).andExpect(status().isOk()).andExpect(view().name("register"));
        mockMvc.perform(get("/css/clinic.css")).andExpect(status().isOk());
        mockMvc.perform(get("/js/api.js")).andExpect(status().isOk());
    }

    @Test
    void portalPagesRedirectWhenUnauthenticated() throws Exception {
        mockMvc.perform(get("/admin/dashboard")).andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/login"));
        mockMvc.perform(get("/doctor/dashboard")).andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/login"));
        mockMvc.perform(get("/patient/dashboard")).andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/login"));
    }

    @Test
    void authenticatedPortalTemplatesRender() throws Exception {
        mockMvc.perform(get("/admin/dashboard").header("Authorization", bearer("admin@smartclinic.local", "ADMIN")))
                .andExpect(status().isOk()).andExpect(view().name("admin/dashboard"));
        mockMvc.perform(get("/admin/doctors").header("Authorization", bearer("admin@smartclinic.local", "ADMIN")))
                .andExpect(status().isOk()).andExpect(view().name("admin/doctors"));
        mockMvc.perform(get("/admin/doctors/new").header("Authorization", bearer("admin@smartclinic.local", "ADMIN")))
                .andExpect(status().isOk()).andExpect(view().name("admin/doctor-form"));
        mockMvc.perform(get("/admin/doctors/" + doctorId + "/edit").header("Authorization", bearer("admin@smartclinic.local", "ADMIN")))
                .andExpect(status().isOk()).andExpect(view().name("admin/doctor-form"));
        mockMvc.perform(get("/admin/patients").header("Authorization", bearer("admin@smartclinic.local", "ADMIN")))
                .andExpect(status().isOk()).andExpect(view().name("admin/patients"));
        mockMvc.perform(get("/admin/appointments").header("Authorization", bearer("admin@smartclinic.local", "ADMIN")))
                .andExpect(status().isOk()).andExpect(view().name("admin/appointments"));

        mockMvc.perform(get("/doctor/dashboard").header("Authorization", bearer("doctor@smartclinic.local", "DOCTOR")))
                .andExpect(status().isOk()).andExpect(view().name("doctor/dashboard"));
        mockMvc.perform(get("/doctor/appointments").header("Authorization", bearer("doctor@smartclinic.local", "DOCTOR")))
                .andExpect(status().isOk()).andExpect(view().name("doctor/appointments"));
        mockMvc.perform(get("/doctor/prescriptions").header("Authorization", bearer("doctor@smartclinic.local", "DOCTOR")))
                .andExpect(status().isOk()).andExpect(view().name("doctor/prescriptions"));
        mockMvc.perform(get("/doctor/patients/" + patientId).header("Authorization", bearer("doctor@smartclinic.local", "DOCTOR")))
                .andExpect(status().isOk()).andExpect(view().name("doctor/patient"));

        mockMvc.perform(get("/patient/dashboard").header("Authorization", bearer("patient@smartclinic.local", "PATIENT")))
                .andExpect(status().isOk()).andExpect(view().name("patient/dashboard"));
        mockMvc.perform(get("/patient/doctors").header("Authorization", bearer("patient@smartclinic.local", "PATIENT")))
                .andExpect(status().isOk()).andExpect(view().name("patient/doctors"));
        mockMvc.perform(get("/patient/doctors/" + doctorId).header("Authorization", bearer("patient@smartclinic.local", "PATIENT")))
                .andExpect(status().isOk()).andExpect(view().name("patient/doctor-detail"));
        mockMvc.perform(get("/patient/appointments").header("Authorization", bearer("patient@smartclinic.local", "PATIENT")))
                .andExpect(status().isOk()).andExpect(view().name("patient/appointments"));
        mockMvc.perform(get("/patient/prescriptions").header("Authorization", bearer("patient@smartclinic.local", "PATIENT")))
                .andExpect(status().isOk()).andExpect(view().name("patient/prescriptions"));
        mockMvc.perform(get("/patient/profile").header("Authorization", bearer("patient@smartclinic.local", "PATIENT")))
                .andExpect(status().isOk()).andExpect(view().name("patient/profile"));
    }

    @Test
    void patientCannotOpenAdminPages() throws Exception {
        mockMvc.perform(get("/admin/dashboard").header("Authorization", bearer("patient@smartclinic.local", "PATIENT")))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?denied=true"));
    }

    private String bearer(String email, String role) {
        return "Bearer " + tokenService.generateToken(email, role);
    }

    private User createUser(String email, Role role) {
        User user = new User();
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode("Password123!"));
        user.setRole(role);
        return userRepository.save(user);
    }
}
