package com.smartclinic.service;

import com.smartclinic.dto.PrescriptionRequest;
import com.smartclinic.dto.PrescriptionResponse;
import com.smartclinic.entity.Appointment;
import com.smartclinic.entity.Doctor;
import com.smartclinic.entity.Patient;
import com.smartclinic.entity.Prescription;
import com.smartclinic.entity.Role;
import com.smartclinic.entity.User;
import com.smartclinic.exception.ForbiddenException;
import com.smartclinic.exception.InvalidRequestException;
import com.smartclinic.exception.ResourceNotFoundException;
import com.smartclinic.repository.AppointmentRepository;
import com.smartclinic.repository.DoctorRepository;
import com.smartclinic.repository.PatientRepository;
import com.smartclinic.repository.PrescriptionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PrescriptionService {

    private final PrescriptionRepository prescriptionRepository;
    private final AppointmentRepository appointmentRepository;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;
    private final CurrentUserService currentUserService;
    private final AuditService auditService;

    public PrescriptionService(
            PrescriptionRepository prescriptionRepository,
            AppointmentRepository appointmentRepository,
            DoctorRepository doctorRepository,
            PatientRepository patientRepository,
            CurrentUserService currentUserService,
            AuditService auditService
    ) {
        this.prescriptionRepository = prescriptionRepository;
        this.appointmentRepository = appointmentRepository;
        this.doctorRepository = doctorRepository;
        this.patientRepository = patientRepository;
        this.currentUserService = currentUserService;
        this.auditService = auditService;
    }

    @Transactional
    public PrescriptionResponse create(PrescriptionRequest request) {
        User current = currentUserService.requireCurrentUser();
        if (current.getRole() != Role.DOCTOR && current.getRole() != Role.ADMIN) {
            throw new ForbiddenException("Only doctors can create prescriptions");
        }
        Appointment appointment = appointmentRepository.findById(request.getAppointmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found"));
        Doctor doctor = appointment.getDoctor();
        Patient patient = appointment.getPatient();

        if (current.getRole() == Role.DOCTOR) {
            Doctor currentDoctor = doctorRepository.findByUser_Id(current.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Doctor profile not found"));
            if (!currentDoctor.getId().equals(doctor.getId())) {
                throw new ForbiddenException("You cannot prescribe for another doctor's appointment");
            }
        }
        if (request.getDoctorId() != null && !request.getDoctorId().equals(doctor.getId())) {
            throw new InvalidRequestException("Prescription doctor must match the appointment doctor");
        }
        if (request.getPatientId() != null && !request.getPatientId().equals(patient.getId())) {
            throw new InvalidRequestException("Prescription patient must match the appointment patient");
        }

        Prescription prescription = new Prescription();
        prescription.setAppointment(appointment);
        prescription.setDoctor(doctor);
        prescription.setPatient(patient);
        prescription.setMedication(request.getMedication());
        prescription.setDosage(request.getDosage());
        prescription.setInstructions(request.getInstructions());
        Prescription saved = prescriptionRepository.save(prescription);
        auditService.record(current.getId(), current.getEmail(), "PRESCRIPTION_CREATED", "Prescription " + saved.getId());
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<PrescriptionResponse> listForCurrentUser() {
        User current = currentUserService.requireCurrentUser();
        if (current.getRole() == Role.ADMIN) {
            return prescriptionRepository.findAll().stream().map(this::toResponse).toList();
        }
        if (current.getRole() == Role.DOCTOR) {
            Doctor doctor = doctorRepository.findByUser_Id(current.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Doctor profile not found"));
            return prescriptionRepository.findByDoctorIdOrderByCreatedAtDesc(doctor.getId())
                    .stream()
                    .map(this::toResponse)
                    .toList();
        }
        Patient patient = patientRepository.findByUser_Id(current.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Patient profile not found"));
        return prescriptionRepository.findByPatientIdOrderByCreatedAtDesc(patient.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public PrescriptionResponse getById(Long id) {
        Prescription prescription = prescriptionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Prescription not found"));
        assertCanAccess(prescription);
        return toResponse(prescription);
    }

    @Transactional(readOnly = true)
    public List<PrescriptionResponse> getByAppointment(Long appointmentId) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found"));
        Prescription probe = new Prescription();
        probe.setAppointment(appointment);
        probe.setDoctor(appointment.getDoctor());
        probe.setPatient(appointment.getPatient());
        assertCanAccess(probe);
        return prescriptionRepository.findByAppointmentId(appointmentId).stream().map(this::toResponse).toList();
    }

    private void assertCanAccess(Prescription prescription) {
        User current = currentUserService.requireCurrentUser();
        if (current.getRole() == Role.ADMIN) {
            return;
        }
        if (current.getRole() == Role.DOCTOR) {
            Doctor doctor = doctorRepository.findByUser_Id(current.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Doctor profile not found"));
            if (prescription.getDoctor().getId().equals(doctor.getId())) {
                return;
            }
        }
        if (current.getRole() == Role.PATIENT) {
            Patient patient = patientRepository.findByUser_Id(current.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Patient profile not found"));
            if (prescription.getPatient().getId().equals(patient.getId())) {
                return;
            }
        }
        throw new ForbiddenException("You cannot access this prescription");
    }

    private PrescriptionResponse toResponse(Prescription prescription) {
        PrescriptionResponse response = new PrescriptionResponse();
        response.setId(prescription.getId());
        response.setAppointmentId(prescription.getAppointment().getId());
        response.setDoctorId(prescription.getDoctor().getId());
        response.setPatientId(prescription.getPatient().getId());
        response.setMedication(prescription.getMedication());
        response.setDosage(prescription.getDosage());
        response.setInstructions(prescription.getInstructions());
        response.setCreatedAt(prescription.getCreatedAt());
        return response;
    }
}
