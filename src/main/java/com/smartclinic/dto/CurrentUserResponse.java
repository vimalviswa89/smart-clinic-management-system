package com.smartclinic.dto;

import com.smartclinic.entity.Role;

public class CurrentUserResponse {

    private Long userId;
    private String email;
    private Role role;
    private String name;
    private Long profileId;

    public CurrentUserResponse(Long userId, String email, Role role, String name, Long profileId) {
        this.userId = userId;
        this.email = email;
        this.role = role;
        this.name = name;
        this.profileId = profileId;
    }

    public Long getUserId() {
        return userId;
    }

    public String getEmail() {
        return email;
    }

    public Role getRole() {
        return role;
    }

    public String getName() {
        return name;
    }

    public Long getProfileId() {
        return profileId;
    }
}
