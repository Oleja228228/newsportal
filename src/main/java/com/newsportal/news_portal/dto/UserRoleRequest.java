package com.newsportal.news_portal.dto;

import com.newsportal.news_portal.entity.Role;
import jakarta.validation.constraints.NotNull;

public class UserRoleRequest {

    @NotNull
    private Role role;

    public UserRoleRequest(){}

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }
}
