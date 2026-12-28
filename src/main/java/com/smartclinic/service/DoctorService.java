package com.smartclinic.service;

import com.smartclinic.dto.AvailabilityResponse;
import com.smartclinic.dto.DoctorRequest;
import com.smartclinic.dto.DoctorResponse;
import com.smartclinic.entity.Doctor;
import com.smartclinic.entity.DoctorAvailability;
import com.smartclinic.entity.Role;
import com.smartclinic.entity.Speciality;
import com.smartclinic.entity.User;
import com.smartclinic.exception.DuplicateResourceException;
import com.smartclinic.exception.InvalidRequestException;
import com.smartclinic.exception.ResourceNotFoundException;
import com.smartclinic.repository.DoctorAvailabilityRepository;
import com.smartclinic.repository.DoctorRepository;
import com.smartclinic.repository.SpecialityRepository;
import com.smartclinic.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;

@Service
public class DoctorService {

    private final DoctorRepository doctorRepository;
    private final UserRepository userRepository;
    private final SpecialityRepository specialityRepository;
    private final DoctorAvailabilityRepository availabilityRepository;
    private final PasswordEncoder passwordEncoder;
    private final CurrentUserService currentUserService;

    public DoctorService(
            DoctorRepository doctorRepository,
            UserRepository userRepository,
            SpecialityRepository specialityRepository,
            DoctorAvailabilityRepository availabilityRepository,
            PasswordEncoder passwordEncoder,
            CurrentUserService currentUserService
    ) {
        this.doctorRepository = doctorRepository;
        this.userRepository = userRepository;
        this.specialityRepository = specialityRepository;
        this.availabilityRepository = availabilityRepository;
        this.passwordEncoder = passwordEncoder;
        this.currentUserService = currentUserService;
    }

    @Transactional(readOnly = true)
    public List<DoctorResponse> search(String name, String speciality, LocalDate availableDate) {
        List<Doctor> doctors;
        if (availableDate != null && speciality != null && !speciality.isBlank()) {
            doctors = doctorRepository.findActiveBySpecialityAndAvailableDate(speciality, availableDate);
        } else if (availableDate != null) {
            doctors = doctorRepository.findActiveByAvailableDate(availableDate);
        } else if (speciality != null && !speciality.isBlank()) {
            doctors = doctorRepository.findBySpeciality_NameIgnoreCaseAndActiveTrue(speciality);
        } else if (name != null && !name.isBlank()) {
            doctors = doctorRepository.findByNameContainingIgnoreCase(name);
        } else if (currentUserService.requireCurrentUser().getRole() == Role.ADMIN) {
            doctors = doctorRepository.findAll();
        } else {
            doctors = doctorRepository.findByActiveTrue();
        }
        return doctors.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public DoctorResponse getById(Long id) {
        return toResponse(requireDoctor(id));
    }

    @Transactional(readOnly = true)
    public List<DoctorResponse> getBySpecialityId(Long specialityId) {
        Speciality speciality = specialityRepository.findById(specialityId)
                .orElseThrow(() -> new ResourceNotFoundException("Speciality not found"));
        return doctorRepository.findBySpeciality_NameIgnoreCaseAndActiveTrue(speciality.getName())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AvailabilityResponse> getAvailability(Long doctorId, LocalDate date) {
        requireDoctor(doctorId);
        List<DoctorAvailability> windows = date == null
                ? availabilityRepository.findAll().stream().filter(item -> item.getDoctor().getId().equals(doctorId)).toList()
                : availabilityRepository.findByDoctorIdAndAvailableDate(doctorId, date);
        return windows.stream().map(this::toAvailability).toList();
    }

    @Transactional
    public DoctorResponse create(DoctorRequest request) {
        if (request.getPassword() == null || request.getPassword().isBlank()) {
            throw new InvalidRequestException("Password is required when creating a doctor");
        }
        if (userRepository.existsByEmail(request.getEmail()) || doctorRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new DuplicateResourceException("Email is already registered");
        }
        Speciality speciality = specialityRepository.findById(request.getSpecialityId())
                .orElseThrow(() -> new ResourceNotFoundException("Speciality not found"));

        User user = new User();
        user.setEmail(request.getEmail());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setRole(Role.DOCTOR);
        userRepository.save(user);

        Doctor doctor = new Doctor();
        doctor.setUser(user);
        apply(doctor, request, speciality);
        doctor.setActive(request.getActive() == null || request.getActive());
        return toResponse(doctorRepository.save(doctor));
    }

    @Transactional
    public DoctorResponse update(Long id, DoctorRequest request) {
        Doctor doctor = requireDoctor(id);
        Speciality speciality = specialityRepository.findById(request.getSpecialityId())
                .orElseThrow(() -> new ResourceNotFoundException("Speciality not found"));
        if (!doctor.getEmail().equalsIgnoreCase(request.getEmail())
                && (userRepository.existsByEmail(request.getEmail()) || doctorRepository.findByEmail(request.getEmail()).isPresent())) {
            throw new DuplicateResourceException("Email is already registered");
        }
        doctor.getUser().setEmail(request.getEmail());
        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            doctor.getUser().setPasswordHash(passwordEncoder.encode(request.getPassword()));
        }
        apply(doctor, request, speciality);
        if (request.getActive() != null) {
            doctor.setActive(request.getActive());
            doctor.getUser().setEnabled(request.getActive());
        }
        return toResponse(doctorRepository.save(doctor));
    }

    public boolean validateLogin(String email, String rawPassword) {
        return userRepository.findByEmail(email)
                .filter(user -> user.getRole() == Role.DOCTOR)
                .filter(user -> passwordEncoder.matches(rawPassword, user.getPasswordHash()))
                .isPresent();
    }

    private void apply(Doctor doctor, DoctorRequest request, Speciality speciality) {
        doctor.setName(request.getName());
        doctor.setEmail(request.getEmail());
        doctor.setPhone(request.getPhone());
        doctor.setSpeciality(speciality);
        doctor.setAvailabilityTimes(request.getAvailabilityTimes() == null
                ? new HashSet<>()
                : new HashSet<>(request.getAvailabilityTimes()));
    }

    private Doctor requireDoctor(Long id) {
        return doctorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found"));
    }

    private DoctorResponse toResponse(Doctor doctor) {
        DoctorResponse response = new DoctorResponse();
        response.setId(doctor.getId());
        response.setName(doctor.getName());
        response.setEmail(doctor.getEmail());
        response.setPhone(doctor.getPhone());
        response.setSpecialityId(doctor.getSpeciality().getId());
        response.setSpecialityName(doctor.getSpeciality().getName());
        response.setAvailabilityTimes(new HashSet<>(doctor.getAvailabilityTimes()));
        response.setActive(doctor.isActive());
        return response;
    }

    private AvailabilityResponse toAvailability(DoctorAvailability availability) {
        AvailabilityResponse response = new AvailabilityResponse();
        response.setId(availability.getId());
        response.setAvailableDate(availability.getAvailableDate());
        response.setStartTime(availability.getStartTime());
        response.setEndTime(availability.getEndTime());
        response.setSlotDurationMinutes(availability.getSlotDurationMinutes());
        return response;
    }
}
