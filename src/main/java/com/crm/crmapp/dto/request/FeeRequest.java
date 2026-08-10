package com.crm.crmapp.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class FeeRequest {
    @NotNull(message = "Employee id is required")
    private Long employeeId;

    private Long contactId;
    private String description;

    @PositiveOrZero
    private Double hoursWorked;

    @PositiveOrZero
    private Double hourlyRate;
}
