package com.smartclinic.service;

import com.smartclinic.dto.PatientResponse;
import com.smartclinic.dto.PatientUpdateRequest;
import com.smartclinic.entity.Patient;
import com.smartclinic.entity.Role;
import com.smartclinic.entity.User;
import com.smartclinic.exception.DuplicateResourceException;
import com.smartclinic.exception.ForbiddenException;
import com.smartclinic.exception.ResourceNotFoundException;
import com.smartclinic.repository.PatientRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;

@Service
public class PatientService {

    private final PatientRepository patientRepository;
    private final CurrentUserService currentUserService;

    public PatientService(PatientRepository patientRepository, CurrentUserService currentUserService) {
        this.patientRepository = patientRepository;
        this.currentUserService = currentUserService;
    }

    @Transactional(readOnly = true)
    public List<PatientResponse> listAll() {
        User current = currentUserService.requireCurrentUser();
        if (current.getRole() != Role.ADMIN) {
            throw new ForbiddenException("Only admins can list patients");
        }
        return patientRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public PatientResponse getById(Long id) {
        Patient patient = requirePatient(id);
        assertCanAccess(patient);
        return toResponse(patient);
    }

    @Transactional
    public PatientResponse update(Long id, PatientUpdateRequest request) {
        Patient patient = requirePatient(id);
        assertCanAccess(patient);
        patientRepository.findByPhone(request.getPhone())
                .filter(existing -> !existing.getId().equals(patient.getId()))
                .ifPresent(existing -> {
                    throw new DuplicateResourceException("Phone number is already registered");
                });
        patient.setName(request.getName());
        patient.setPhone(request.getPhone());
        patient.setDateOfBirth(request.getDateOfBirth());
        patient.setGender(request.getGender());
        patient.setAddress(request.getAddress());
        patient.setAllergies(request.getAllergies() == null ? new HashSet<>() : new HashSet<>(request.getAllergies()));
        return toResponse(patientRepository.save(patient));
    }

    private void assertCanAccess(Patient patient) {
        User current = currentUserService.requireCurrentUser();
        if (current.getRole() == Role.ADMIN || current.getRole() == Role.DOCTOR) {
            return;
        }
        if (current.getRole() == Role.PATIENT && patient.getUser().getId().equals(current.getId())) {
            return;
        }
        throw new ForbiddenException("You cannot access another patient's records");
    }

    private Patient requirePatient(Long id) {
        return patientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found"));
    }

    private PatientResponse toResponse(Patient patient) {
        PatientResponse response = new PatientResponse();
        response.setId(patient.getId());
        response.setName(patient.getName());
        response.setEmail(patient.getEmail());
        response.setPhone(patient.getPhone());
        response.setDateOfBirth(patient.getDateOfBirth());
        response.setGender(patient.getGender());
        response.setAddress(patient.getAddress());
        response.setAllergies(new HashSet<>(patient.getAllergies()));
        return response;
    }
}
