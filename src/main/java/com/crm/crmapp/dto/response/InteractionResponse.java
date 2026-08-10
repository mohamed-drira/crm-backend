package com.crm.crmapp.dto.response;

import com.crm.crmapp.entity.enums.InteractionType;
import lombok.*;

import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class InteractionResponse {
    private Long id;
    private Long contactId;
    private Long employeeId;
    private InteractionType type;
    private String notes;
    private LocalDateTime date;
}
