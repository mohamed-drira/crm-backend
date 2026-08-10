package com.crm.crmapp.dto.response;

import lombok.*;

import java.time.LocalDate;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class FeeResponse {
    private Long id;
    private Long employeeId;
    private Long contactId;
    private String description;
    private Double hoursWorked;
    private Double hourlyRate;
    private Double amount;
    private LocalDate date;
}
