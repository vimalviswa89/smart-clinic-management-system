package com.smartclinic.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalTime;
import java.util.HashSet;
import java.util.Set;

public class DoctorRequest {

    @NotBlank
    @Size(max = 120)
    private String name;

    @NotBlank
    @Email
    private String email;

    @Size(min = 8, max = 72)
    private String password;

    @NotBlank
    @Pattern(regexp = "^[0-9+\\- ]{7,20}$")
    private String phone;

    @NotNull
    private Long specialityId;

    private Set<LocalTime> availabilityTimes = new HashSet<>();

    private Boolean active;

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

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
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

    public Set<LocalTime> getAvailabilityTimes() {
        return availabilityTimes;
    }

    public void setAvailabilityTimes(Set<LocalTime> availabilityTimes) {
        this.availabilityTimes = availabilityTimes;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }
}
