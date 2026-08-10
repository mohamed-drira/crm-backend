package com.crm.crmapp.dto.response;

import lombok.*;

import java.time.LocalDate;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class PayrollResponse {
    private Long id;
    private Long employeeId;
    private String employeeName;
    private Integer month;
    private Integer year;
    private Double baseSalary;
    private Double bonuses;
    private Double deductions;
    private Double overtimeHours;
    private Double netSalary;
    private LocalDate generatedDate;
}
