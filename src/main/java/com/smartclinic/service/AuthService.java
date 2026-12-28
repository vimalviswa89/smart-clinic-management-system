package com.smartclinic.service;

import com.smartclinic.dto.AuthResponse;
import com.smartclinic.dto.CurrentUserResponse;
import com.smartclinic.dto.LoginRequest;
import com.smartclinic.dto.RegisterRequest;
import com.smartclinic.entity.Doctor;
import com.smartclinic.entity.Patient;
import com.smartclinic.entity.Role;
import com.smartclinic.entity.User;
import com.smartclinic.exception.DuplicateResourceException;
import com.smartclinic.exception.InvalidRequestException;
import com.smartclinic.repository.DoctorRepository;
import com.smartclinic.repository.PatientRepository;
import com.smartclinic.repository.UserRepository;
import com.smartclinic.security.TokenService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;
    private final AuthenticationManager authenticationManager;
    private final AuditService auditService;
    private final CurrentUserService currentUserService;

    public AuthService(
            UserRepository userRepository,
            PatientRepository patientRepository,
            DoctorRepository doctorRepository,
            PasswordEncoder passwordEncoder,
            TokenService tokenService,
            AuthenticationManager authenticationManager,
            AuditService auditService,
            CurrentUserService currentUserService
    ) {
        this.userRepository = userRepository;
        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
        this.authenticationManager = authenticationManager;
        this.auditService = auditService;
        this.currentUserService = currentUserService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (request.getRole() != null && request.getRole() != Role.PATIENT) {
            throw new InvalidRequestException("Patients cannot register as ADMIN or DOCTOR");
        }
        if (userRepository.existsByEmail(request.getEmail()) || patientRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Email is already registered");
        }
        if (patientRepository.findByPhone(request.getPhone()).isPresent()) {
            throw new DuplicateResourceException("Phone number is already registered");
        }

        User user = new User();
        user.setEmail(request.getEmail());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setRole(Role.PATIENT);
        userRepository.save(user);

        Patient patient = new Patient();
        patient.setUser(user);
        patient.setName(request.getName());
        patient.setEmail(request.getEmail());
        patient.setPhone(request.getPhone());
        patient.setDateOfBirth(request.getDateOfBirth());
        patient.setGender(request.getGender());
        patient.setAddress(request.getAddress());
        patientRepository.save(patient);

        auditService.record(user.getId(), user.getEmail(), "USER_REGISTERED", "Patient registered");
        return toAuthResponse(user);
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new InvalidRequestException("Invalid email or password"));
        auditService.record(user.getId(), user.getEmail(), "USER_LOGIN", "User logged in");
        return toAuthResponse(user);
    }

    @Transactional(readOnly = true)
    public CurrentUserResponse currentUser() {
        User user = currentUserService.requireCurrentUser();
        if (user.getRole() == Role.DOCTOR) {
            Doctor doctor = doctorRepository.findByUser_Id(user.getId()).orElse(null);
            return new CurrentUserResponse(
                    user.getId(),
                    user.getEmail(),
                    user.getRole(),
                    doctor == null ? user.getEmail() : doctor.getName(),
                    doctor == null ? null : doctor.getId()
            );
        }
        if (user.getRole() == Role.PATIENT) {
            Patient patient = patientRepository.findByUser_Id(user.getId()).orElse(null);
            return new CurrentUserResponse(
                    user.getId(),
                    user.getEmail(),
                    user.getRole(),
                    patient == null ? user.getEmail() : patient.getName(),
                    patient == null ? null : patient.getId()
            );
        }
        return new CurrentUserResponse(user.getId(), user.getEmail(), user.getRole(), "Clinic Admin", null);
    }

    private AuthResponse toAuthResponse(User user) {
        String token = tokenService.generateToken(user.getEmail(), user.getRole().name());
        return new AuthResponse(token, user.getId(), user.getEmail(), user.getRole());
    }
}
