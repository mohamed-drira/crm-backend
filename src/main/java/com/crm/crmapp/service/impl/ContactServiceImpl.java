package com.crm.crmapp.service.impl;

import com.crm.crmapp.dto.request.ContactRequest;
import com.crm.crmapp.dto.response.ContactResponse;
import com.crm.crmapp.entity.Contact;
import com.crm.crmapp.entity.Employee;
import com.crm.crmapp.exception.ResourceNotFoundException;
import com.crm.crmapp.repository.ContactRepository;
import com.crm.crmapp.repository.EmployeeRepository;
import com.crm.crmapp.service.ContactService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ContactServiceImpl implements ContactService {

    private final ContactRepository contactRepository;
    private final EmployeeRepository employeeRepository;

    @Override
    public ContactResponse create(ContactRequest request) {
        Contact contact = Contact.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .company(request.getCompany())
                .type(request.getType())
                .assignedEmployee(resolveEmployee(request.getAssignedEmployeeId()))
                .build();
        return toResponse(contactRepository.save(contact));
    }

    @Override
    public ContactResponse update(Long id, ContactRequest request) {
        Contact contact = findEntity(id);
        contact.setFirstName(request.getFirstName());
        contact.setLastName(request.getLastName());
        contact.setEmail(request.getEmail());
        contact.setPhone(request.getPhone());
        contact.setCompany(request.getCompany());
        contact.setType(request.getType());
        contact.setAssignedEmployee(resolveEmployee(request.getAssignedEmployeeId()));
        return toResponse(contactRepository.save(contact));
    }

    @Override
    @Transactional(readOnly = true)
    public ContactResponse getById(Long id) {
        return toResponse(findEntity(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ContactResponse> getAll() {
        return contactRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ContactResponse> search(String keyword) {
        return contactRepository.search(keyword).stream().map(this::toResponse).toList();
    }

    @Override
    public void delete(Long id) {
        if (!contactRepository.existsById(id)) {
            throw ResourceNotFoundException.of("Contact", id);
        }
        contactRepository.deleteById(id);
    }

    private Employee resolveEmployee(Long employeeId) {
        if (employeeId == null) return null;
        return employeeRepository.findById(employeeId)
                .orElseThrow(() -> ResourceNotFoundException.of("Employee", employeeId));
    }

    private Contact findEntity(Long id) {
        return contactRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Contact", id));
    }

    private ContactResponse toResponse(Contact c) {
        return ContactResponse.builder()
                .id(c.getId())
                .firstName(c.getFirstName())
                .lastName(c.getLastName())
                .email(c.getEmail())
                .phone(c.getPhone())
                .company(c.getCompany())
                .type(c.getType())
                .assignedEmployeeId(c.getAssignedEmployee() != null ? c.getAssignedEmployee().getId() : null)
                .assignedEmployeeName(c.getAssignedEmployee() != null
                        ? c.getAssignedEmployee().getFirstName() + " " + c.getAssignedEmployee().getLastName()
                        : null)
                .build();
    }
}
