package com.crm.crmapp.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class InvoiceRequest {
    @NotNull(message = "Contact id is required")
    private Long contactId;

    @NotNull(message = "Issue date is required")
    private LocalDate issueDate;

    private LocalDate dueDate;

    @NotNull @Positive(message = "Amount must be positive")
    private Double amount;
}
