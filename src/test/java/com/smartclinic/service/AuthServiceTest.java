package com.smartclinic.service;

import com.smartclinic.dto.RegisterRequest;
import com.smartclinic.entity.Role;
import com.smartclinic.exception.DuplicateResourceException;
import com.smartclinic.exception.InvalidRequestException;
import com.smartclinic.repository.PatientRepository;
import com.smartclinic.repository.UserRepository;
import com.smartclinic.security.TokenService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private PatientRepository patientRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private TokenService tokenService;
    @Mock
    private AuthenticationManager authenticationManager;
    @Mock
    private AuditService auditService;

    @InjectMocks
    private AuthService authService;

    @Test
    void registerRejectsAdminRole() {
        RegisterRequest request = new RegisterRequest();
        request.setName("Fake Admin");
        request.setEmail("admin@smartclinic.local");
        request.setPassword("Password123!");
        request.setPhone("9123400001");
        request.setRole(Role.ADMIN);

        assertThrows(InvalidRequestException.class, () -> authService.register(request));
    }

    @Test
    void registerRejectsDuplicateEmail() {
        RegisterRequest request = new RegisterRequest();
        request.setName("Meera Kapoor");
        request.setEmail("meera.kapoor@smartclinic.local");
        request.setPassword("Password123!");
        request.setPhone("9123400001");
        when(userRepository.existsByEmail("meera.kapoor@smartclinic.local")).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> authService.register(request));
    }
}
