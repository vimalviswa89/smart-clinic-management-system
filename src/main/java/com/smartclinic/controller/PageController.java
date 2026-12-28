package com.smartclinic.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class PageController {

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String register() {
        return "register";
    }

    @GetMapping("/admin/dashboard")
    public String adminDashboard() {
        return "admin/dashboard";
    }

    @GetMapping("/admin/doctors")
    public String adminDoctors() {
        return "admin/doctors";
    }

    @GetMapping("/admin/doctors/new")
    public String adminDoctorNew(Model model) {
        model.addAttribute("doctorId", null);
        return "admin/doctor-form";
    }

    @GetMapping("/admin/doctors/{id}/edit")
    public String adminDoctorEdit(@PathVariable Long id, Model model) {
        model.addAttribute("doctorId", id);
        return "admin/doctor-form";
    }

    @GetMapping("/admin/patients")
    public String adminPatients() {
        return "admin/patients";
    }

    @GetMapping("/admin/appointments")
    public String adminAppointments() {
        return "admin/appointments";
    }

    @GetMapping("/doctor/dashboard")
    public String doctorDashboard() {
        return "doctor/dashboard";
    }

    @GetMapping("/doctor/appointments")
    public String doctorAppointments() {
        return "doctor/appointments";
    }

    @GetMapping("/doctor/patients/{id}")
    public String doctorPatient(@PathVariable Long id, Model model) {
        model.addAttribute("patientId", id);
        return "doctor/patient";
    }

    @GetMapping("/doctor/prescriptions")
    public String doctorPrescriptions() {
        return "doctor/prescriptions";
    }

    @GetMapping("/patient/dashboard")
    public String patientDashboard() {
        return "patient/dashboard";
    }

    @GetMapping("/patient/doctors")
    public String patientDoctors() {
        return "patient/doctors";
    }

    @GetMapping("/patient/doctors/{id}")
    public String patientDoctorDetail(@PathVariable Long id, Model model) {
        model.addAttribute("doctorId", id);
        return "patient/doctor-detail";
    }

    @GetMapping("/patient/appointments")
    public String patientAppointments() {
        return "patient/appointments";
    }

    @GetMapping("/patient/prescriptions")
    public String patientPrescriptions() {
        return "patient/prescriptions";
    }

    @GetMapping("/patient/profile")
    public String patientProfile() {
        return "patient/profile";
    }
}
