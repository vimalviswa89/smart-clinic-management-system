package com.smartclinic.service;

import com.smartclinic.dto.AppointmentRequest;
import com.smartclinic.dto.AppointmentResponse;
import com.smartclinic.entity.Appointment;
import com.smartclinic.entity.AppointmentStatus;
import com.smartclinic.entity.Doctor;
import com.smartclinic.entity.DoctorAvailability;
import com.smartclinic.entity.Patient;
import com.smartclinic.entity.Role;
import com.smartclinic.entity.User;
import com.smartclinic.exception.AppointmentConflictException;
import com.smartclinic.exception.ForbiddenException;
import com.smartclinic.exception.InvalidRequestException;
import com.smartclinic.exception.ResourceNotFoundException;
import com.smartclinic.repository.AppointmentRepository;
import com.smartclinic.repository.DoctorAvailabilityRepository;
import com.smartclinic.repository.DoctorRepository;
import com.smartclinic.repository.PatientRepository;
import com.smartclinic.util.AppointmentRules;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;
    private final DoctorAvailabilityRepository availabilityRepository;
    private final CurrentUserService currentUserService;
    private final AuditService auditService;

    public AppointmentService(
            AppointmentRepository appointmentRepository,
            DoctorRepository doctorRepository,
            PatientRepository patientRepository,
            DoctorAvailabilityRepository availabilityRepository,
            CurrentUserService currentUserService,
            AuditService auditService
    ) {
        this.appointmentRepository = appointmentRepository;
        this.doctorRepository = doctorRepository;
        this.patientRepository = patientRepository;
        this.availabilityRepository = availabilityRepository;
        this.currentUserService = currentUserService;
        this.auditService = auditService;
    }

    @Transactional
    public AppointmentResponse book(AppointmentRequest request) {
        User current = currentUserService.requireCurrentUser();
        Doctor doctor = doctorRepository.findById(request.getDoctorId())
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found"));
        if (!doctor.isActive()) {
            throw new InvalidRequestException("Doctor is not available for booking");
        }
        Patient patient = resolvePatientForBooking(current, request.getPatientId());
        LocalDateTime appointmentTime = request.getAppointmentTime();
        assertDoctorAvailable(doctor, appointmentTime);
        assertNoOverlap(doctor.getId(), appointmentTime);

        Appointment appointment = new Appointment();
        appointment.setDoctor(doctor);
        appointment.setPatient(patient);
        appointment.setAppointmentTime(appointmentTime);
        appointment.setStatus(AppointmentStatus.SCHEDULED);
        appointment.setReason(request.getReason());
        try {
            Appointment saved = appointmentRepository.save(appointment);
            auditService.record(current.getId(), current.getEmail(), "APPOINTMENT_CREATED", "Appointment " + saved.getId());
            return toResponse(saved);
        } catch (DataIntegrityViolationException ex) {
            throw new AppointmentConflictException("The selected appointment slot is already booked");
        }
    }

    @Transactional(readOnly = true)
    public List<AppointmentResponse> listForCurrentUser() {
        User current = currentUserService.requireCurrentUser();
        if (current.getRole() == Role.ADMIN) {
            return appointmentRepository.findAll().stream().map(this::toResponse).toList();
        }
        if (current.getRole() == Role.DOCTOR) {
            Doctor doctor = doctorRepository.findByUser_Id(current.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Doctor profile not found"));
            return getAppointmentsForDoctor(doctor.getId(), null);
        }
        Patient patient = patientRepository.findByUser_Id(current.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Patient profile not found"));
        return getAppointmentsForPatient(patient.getId());
    }

    @Transactional(readOnly = true)
    public AppointmentResponse getById(Long id) {
        Appointment appointment = requireAppointment(id);
        assertCanAccess(appointment);
        return toResponse(appointment);
    }

    @Transactional(readOnly = true)
    public List<AppointmentResponse> getAppointmentsForPatient(Long patientId) {
        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found"));
        User current = currentUserService.requireCurrentUser();
        if (current.getRole() == Role.PATIENT && !patient.getUser().getId().equals(current.getId())) {
            throw new ForbiddenException("You cannot access another patient's appointments");
        }
        if (current.getRole() == Role.DOCTOR) {
            throw new ForbiddenException("Doctors should retrieve appointments by doctor id");
        }
        return appointmentRepository.findByPatientIdOrderByAppointmentTimeAsc(patientId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AppointmentResponse> getAppointmentsForDoctor(Long doctorId, LocalDate date) {
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found"));
        User current = currentUserService.requireCurrentUser();
        if (current.getRole() == Role.DOCTOR && !doctor.getUser().getId().equals(current.getId())) {
            throw new ForbiddenException("You cannot access another doctor's appointments");
        }
        if (current.getRole() == Role.PATIENT) {
            throw new ForbiddenException("Patients cannot list a doctor's full appointment book");
        }
        List<Appointment> appointments = date == null
                ? appointmentRepository.findByDoctorIdOrderByAppointmentTimeAsc(doctorId)
                : appointmentRepository.findByDoctorIdAndAppointmentDate(
                        doctorId,
                        date.atStartOfDay(),
                        date.plusDays(1).atStartOfDay()
                );
        return appointments.stream().map(this::toResponse).toList();
    }

    @Transactional
    public AppointmentResponse updateStatus(Long id, AppointmentStatus newStatus) {
        Appointment appointment = requireAppointment(id);
        User current = currentUserService.requireCurrentUser();
        if (current.getRole() == Role.PATIENT) {
            throw new ForbiddenException("Patients cannot change appointment status");
        }
        if (current.getRole() == Role.DOCTOR) {
            Doctor doctor = doctorRepository.findByUser_Id(current.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Doctor profile not found"));
            if (!appointment.getDoctor().getId().equals(doctor.getId())) {
                throw new ForbiddenException("You cannot update another doctor's appointments");
            }
        }
        assertValidTransition(appointment.getStatus(), newStatus);
        appointment.setStatus(newStatus);
        return toResponse(appointmentRepository.save(appointment));
    }

    @Transactional
    public AppointmentResponse cancel(Long id) {
        Appointment appointment = requireAppointment(id);
        assertCanAccess(appointment);
        if (appointment.getStatus() != AppointmentStatus.SCHEDULED) {
            throw new InvalidRequestException("Only scheduled appointments can be cancelled");
        }
        appointment.setStatus(AppointmentStatus.CANCELLED);
        Appointment saved = appointmentRepository.save(appointment);
        User current = currentUserService.requireCurrentUser();
        auditService.record(current.getId(), current.getEmail(), "APPOINTMENT_CANCELLED", "Appointment " + saved.getId());
        return toResponse(saved);
    }

    private Patient resolvePatientForBooking(User current, Long patientId) {
        if (current.getRole() == Role.PATIENT) {
            Patient patient = patientRepository.findByUser_Id(current.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Patient profile not found"));
            if (patientId != null && !patient.getId().equals(patientId)) {
                throw new ForbiddenException("Patients can only book appointments for themselves");
            }
            return patient;
        }
        if (current.getRole() == Role.ADMIN) {
            if (patientId == null) {
                throw new InvalidRequestException("patientId is required when an admin books an appointment");
            }
            return patientRepository.findById(patientId)
                    .orElseThrow(() -> new ResourceNotFoundException("Patient not found"));
        }
        throw new ForbiddenException("Only patients or admins can book appointments");
    }

    private void assertDoctorAvailable(Doctor doctor, LocalDateTime appointmentTime) {
        LocalDate date = appointmentTime.toLocalDate();
        LocalTime time = appointmentTime.toLocalTime();
        List<DoctorAvailability> windows = availabilityRepository.findByDoctorIdAndAvailableDate(doctor.getId(), date);
        if (!windows.isEmpty()) {
            boolean inWindow = windows.stream().anyMatch(window ->
                    !time.isBefore(window.getStartTime()) && time.isBefore(window.getEndTime()));
            if (!inWindow) {
                throw new InvalidRequestException("Doctor is not available at the selected time");
            }
            return;
        }
        if (!doctor.getAvailabilityTimes().contains(time)) {
            throw new InvalidRequestException("Doctor is not available at the selected time");
        }
    }

    private void assertNoOverlap(Long doctorId, LocalDateTime appointmentTime) {
        List<Appointment> overlapping = appointmentRepository.findActiveOverlapping(
                doctorId,
                AppointmentRules.overlapWindowStart(appointmentTime),
                AppointmentRules.overlapWindowEnd(appointmentTime)
        );
        if (!overlapping.isEmpty()) {
            throw new AppointmentConflictException("The selected appointment overlaps an existing booking");
        }
    }

    private void assertValidTransition(AppointmentStatus current, AppointmentStatus next) {
        if (current != AppointmentStatus.SCHEDULED) {
            throw new InvalidRequestException("Only scheduled appointments can change status");
        }
        if (next == AppointmentStatus.SCHEDULED) {
            throw new InvalidRequestException("Appointment is already scheduled");
        }
    }

    private void assertCanAccess(Appointment appointment) {
        User current = currentUserService.requireCurrentUser();
        if (current.getRole() == Role.ADMIN) {
            return;
        }
        if (current.getRole() == Role.DOCTOR) {
            Doctor doctor = doctorRepository.findByUser_Id(current.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Doctor profile not found"));
            if (appointment.getDoctor().getId().equals(doctor.getId())) {
                return;
            }
        }
        if (current.getRole() == Role.PATIENT) {
            Patient patient = patientRepository.findByUser_Id(current.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Patient profile not found"));
            if (appointment.getPatient().getId().equals(patient.getId())) {
                return;
            }
        }
        throw new ForbiddenException("You cannot access this appointment");
    }

    private Appointment requireAppointment(Long id) {
        return appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found"));
    }

    private AppointmentResponse toResponse(Appointment appointment) {
        AppointmentResponse response = new AppointmentResponse();
        response.setId(appointment.getId());
        response.setDoctorId(appointment.getDoctor().getId());
        response.setDoctorName(appointment.getDoctor().getName());
        response.setPatientId(appointment.getPatient().getId());
        response.setPatientName(appointment.getPatient().getName());
        response.setAppointmentTime(appointment.getAppointmentTime());
        response.setStatus(appointment.getStatus());
        response.setReason(appointment.getReason());
        return response;
    }
}
