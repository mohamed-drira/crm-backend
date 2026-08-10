package com.crm.crmapp.dto.response;

import lombok.*;

import java.time.LocalDate;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class EmployeeResponse {
    private Long id;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String position;
    private Long departmentId;
    private String departmentName;
    private LocalDate hireDate;
    private Double baseSalary;
}
