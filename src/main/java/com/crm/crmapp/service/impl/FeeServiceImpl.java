package com.crm.crmapp.service.impl;

import com.crm.crmapp.dto.request.FeeRequest;
import com.crm.crmapp.dto.response.FeeResponse;
import com.crm.crmapp.entity.Contact;
import com.crm.crmapp.entity.Employee;
import com.crm.crmapp.entity.Fee;
import com.crm.crmapp.exception.ResourceNotFoundException;
import com.crm.crmapp.repository.ContactRepository;
import com.crm.crmapp.repository.EmployeeRepository;
import com.crm.crmapp.repository.FeeRepository;
import com.crm.crmapp.service.FeeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class FeeServiceImpl implements FeeService {

    private final FeeRepository feeRepository;
    private final EmployeeRepository employeeRepository;
    private final ContactRepository contactRepository;

    @Override
    public FeeResponse create(FeeRequest request) {
        Employee employee = employeeRepository.findById(request.getEmployeeId())
                .orElseThrow(() -> ResourceNotFoundException.of("Employee", request.getEmployeeId()));

        Contact contact = null;
        if (request.getContactId() != null) {
            contact = contactRepository.findById(request.getContactId())
                    .orElseThrow(() -> ResourceNotFoundException.of("Contact", request.getContactId()));
        }

        double hours = request.getHoursWorked() != null ? request.getHoursWorked() : 0.0;
        double rate = request.getHourlyRate() != null ? request.getHourlyRate() : 0.0;
        double amount = hours * rate;

        Fee fee = Fee.builder()
                .employee(employee)
                .contact(contact)
                .description(request.getDescription())
                .hoursWorked(hours)
                .hourlyRate(rate)
                .amount(amount)
                .build();

        return toResponse(feeRepository.save(fee));
    }

    @Override
    @Transactional(readOnly = true)
    public List<FeeResponse> getByEmployee(Long employeeId) {
        return feeRepository.findByEmployeeId(employeeId).stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<FeeResponse> getAll() {
        return feeRepository.findAll().stream().map(this::toResponse).toList();
    }

    private FeeResponse toResponse(Fee f) {
        return FeeResponse.builder()
                .id(f.getId())
                .employeeId(f.getEmployee().getId())
                .contactId(f.getContact() != null ? f.getContact().getId() : null)
                .description(f.getDescription())
                .hoursWorked(f.getHoursWorked())
                .hourlyRate(f.getHourlyRate())
                .amount(f.getAmount())
                .date(f.getDate())
                .build();
    }
}
