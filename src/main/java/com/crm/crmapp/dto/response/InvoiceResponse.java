package com.crm.crmapp.dto.response;

import com.crm.crmapp.entity.enums.InvoiceStatus;
import lombok.*;

import java.time.LocalDate;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class InvoiceResponse {
    private Long id;
    private String invoiceNumber;
    private Long contactId;
    private String contactName;
    private LocalDate issueDate;
    private LocalDate dueDate;
    private Double amount;
    private InvoiceStatus status;
}
