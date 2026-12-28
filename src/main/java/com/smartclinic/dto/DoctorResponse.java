package com.smartclinic.dto;

import java.time.LocalTime;
import java.util.Set;

public class DoctorResponse {

    private Long id;
    private String name;
    private String email;
    private String phone;
    private Long specialityId;
    private String specialityName;
    private Set<LocalTime> availabilityTimes;
    private boolean active;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public Long getSpecialityId() {
        return specialityId;
    }

    public void setSpecialityId(Long specialityId) {
        this.specialityId = specialityId;
    }

    public String getSpecialityName() {
        return specialityName;
    }

    public void setSpecialityName(String specialityName) {
        this.specialityName = specialityName;
    }

    public Set<LocalTime> getAvailabilityTimes() {
        return availabilityTimes;
    }

    public void setAvailabilityTimes(Set<LocalTime> availabilityTimes) {
        this.availabilityTimes = availabilityTimes;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
