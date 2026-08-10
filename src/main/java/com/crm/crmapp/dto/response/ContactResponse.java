package com.crm.crmapp.dto.response;

import com.crm.crmapp.entity.enums.ContactType;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ContactResponse {
    private Long id;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String company;
    private ContactType type;
    private Long assignedEmployeeId;
    private String assignedEmployeeName;
}
