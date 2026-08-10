package com.crm.crmapp.service.impl;

import com.crm.crmapp.dto.request.InteractionRequest;
import com.crm.crmapp.dto.response.InteractionResponse;
import com.crm.crmapp.entity.Contact;
import com.crm.crmapp.entity.Employee;
import com.crm.crmapp.entity.Interaction;
import com.crm.crmapp.exception.ResourceNotFoundException;
import com.crm.crmapp.repository.ContactRepository;
import com.crm.crmapp.repository.EmployeeRepository;
import com.crm.crmapp.repository.InteractionRepository;
import com.crm.crmapp.service.InteractionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class InteractionServiceImpl implements InteractionService {

    private final InteractionRepository interactionRepository;
    private final ContactRepository contactRepository;
    private final EmployeeRepository employeeRepository;

    @Override
    public InteractionResponse create(InteractionRequest request) {
        Contact contact = contactRepository.findById(request.getContactId())
                .orElseThrow(() -> ResourceNotFoundException.of("Contact", request.getContactId()));

        Employee employee = null;
        if (request.getEmployeeId() != null) {
            employee = employeeRepository.findById(request.getEmployeeId())
                    .orElseThrow(() -> ResourceNotFoundException.of("Employee", request.getEmployeeId()));
        }

        Interaction interaction = Interaction.builder()
                .contact(contact)
                .employee(employee)
                .type(request.getType())
                .notes(request.getNotes())
                .build();

        return toResponse(interactionRepository.save(interaction));
    }

    @Override
    @Transactional(readOnly = true)
    public List<InteractionResponse> getByContact(Long contactId) {
        return interactionRepository.findByContactId(contactId).stream().map(this::toResponse).toList();
    }

    private InteractionResponse toResponse(Interaction i) {
        return InteractionResponse.builder()
                .id(i.getId())
                .contactId(i.getContact().getId())
                .employeeId(i.getEmployee() != null ? i.getEmployee().getId() : null)
                .type(i.getType())
                .notes(i.getNotes())
                .date(i.getDate())
                .build();
    }
}
