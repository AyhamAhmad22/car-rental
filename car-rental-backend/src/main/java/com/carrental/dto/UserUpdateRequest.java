package com.carrental.dto;

import lombok.Data;

@Data
public class UserUpdateRequest {
    private String name;
    private String email;
    private String phone;
    // Note: password_hash, role, isActive are NOT included
    // These should be updated separately or preserved from existing user
}
