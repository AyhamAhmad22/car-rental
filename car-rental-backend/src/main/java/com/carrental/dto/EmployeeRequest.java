package com.carrental.dto;

import lombok.Data;
import java.time.LocalDate;

@Data
public class EmployeeRequest {
    private String name;
    private String email;
    private String phone;
    private String password; // For new employees, will be hashed
    private String jobTitle;
    private LocalDate hireDate;
    // Note: role is always 'employee' for this endpoint
}
