package com.crm.crmapp.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class EmployeeRequest {

    @NotBlank(message = "First name is required")
    private String firstName;

    @NotBlank(message = "Last name is required")
    private String lastName;

    @NotBlank @Email(message = "A valid email is required")
    private String email;

    private String phone;
    private String position;
    private Long departmentId;
    private LocalDate hireDate;

    @PositiveOrZero(message = "Base salary must be zero or positive")
    private Double baseSalary;
}
