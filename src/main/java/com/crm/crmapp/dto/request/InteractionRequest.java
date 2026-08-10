package com.crm.crmapp.dto.request;

import com.crm.crmapp.entity.enums.InteractionType;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class InteractionRequest {
    @NotNull(message = "Contact id is required")
    private Long contactId;
    private Long employeeId;

    @NotNull(message = "Interaction type is required")
    private InteractionType type;

    private String notes;
}
