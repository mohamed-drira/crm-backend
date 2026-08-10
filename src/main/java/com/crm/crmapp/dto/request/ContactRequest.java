package com.crm.crmapp.dto.request;

import com.crm.crmapp.entity.enums.ContactType;
import jakarta.validation.constraints.*;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ContactRequest {
    @NotBlank(message = "First name is required")
    private String firstName;

    @NotBlank(message = "Last name is required")
    private String lastName;

    @NotBlank @Email(message = "A valid email is required")
    private String email;

    private String phone;
    private String company;

    @NotNull(message = "Contact type is required")
    private ContactType type;

    private Long assignedEmployeeId;
}
