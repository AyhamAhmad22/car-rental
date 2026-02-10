package com.carrental.dto;

import lombok.Data;
import com.carrental.entity.User;

@Data
public class RegisterRequest {
    private String name;
    private String email;
    private String phone;
    private String password;
    private User.Role role = User.Role.customer;
}
