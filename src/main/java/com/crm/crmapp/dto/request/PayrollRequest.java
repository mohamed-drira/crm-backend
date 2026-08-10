package com.crm.crmapp.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class PayrollRequest {
    @NotNull(message = "Employee id is required")
    private Long employeeId;

    @NotNull @Min(1) @Max(12)
    private Integer month;

    @NotNull
    private Integer year;

    @PositiveOrZero
    private Double bonuses;

    @PositiveOrZero
    private Double deductions;

    @PositiveOrZero
    private Double overtimeHours;
}
