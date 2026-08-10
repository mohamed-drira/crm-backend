package com.crm.crmapp.service.impl;

import com.crm.crmapp.dto.request.LeaveRequestDto;
import com.crm.crmapp.dto.response.LeaveRequestResponse;
import com.crm.crmapp.entity.Employee;
import com.crm.crmapp.entity.LeaveRequest;
import com.crm.crmapp.entity.enums.LeaveStatus;
import com.crm.crmapp.exception.BusinessRuleException;
import com.crm.crmapp.exception.ResourceNotFoundException;
import com.crm.crmapp.repository.EmployeeRepository;
import com.crm.crmapp.repository.LeaveRequestRepository;
import com.crm.crmapp.service.LeaveRequestService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class LeaveRequestServiceImpl implements LeaveRequestService {

    private final LeaveRequestRepository leaveRequestRepository;
    private final EmployeeRepository employeeRepository;

    @Override
    public LeaveRequestResponse create(LeaveRequestDto request) {
        if (request.getEndDate().isBefore(request.getStartDate())) {
            throw new BusinessRuleException("End date cannot be before start date");
        }

        Employee employee = employeeRepository.findById(request.getEmployeeId())
                .orElseThrow(() -> ResourceNotFoundException.of("Employee", request.getEmployeeId()));

        LeaveRequest leave = LeaveRequest.builder()
                .employee(employee)
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .reason(request.getReason())
                .status(LeaveStatus.PENDING)
                .build();

        return toResponse(leaveRequestRepository.save(leave));
    }

    @Override
    public LeaveRequestResponse approve(Long id) {
        LeaveRequest leave = findEntity(id);
        leave.setStatus(LeaveStatus.APPROVED);
        return toResponse(leaveRequestRepository.save(leave));
    }

    @Override
    public LeaveRequestResponse reject(Long id) {
        LeaveRequest leave = findEntity(id);
        leave.setStatus(LeaveStatus.REJECTED);
        return toResponse(leaveRequestRepository.save(leave));
    }

    @Override
    @Transactional(readOnly = true)
    public List<LeaveRequestResponse> getByEmployee(Long employeeId) {
        return leaveRequestRepository.findByEmployeeId(employeeId).stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<LeaveRequestResponse> getAll() {
        return leaveRequestRepository.findAll().stream().map(this::toResponse).toList();
    }

    private LeaveRequest findEntity(Long id) {
        return leaveRequestRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("LeaveRequest", id));
    }

    private LeaveRequestResponse toResponse(LeaveRequest l) {
        return LeaveRequestResponse.builder()
                .id(l.getId())
                .employeeId(l.getEmployee().getId())
                .employeeName(l.getEmployee().getFirstName() + " " + l.getEmployee().getLastName())
                .startDate(l.getStartDate())
                .endDate(l.getEndDate())
                .reason(l.getReason())
                .status(l.getStatus())
                .requestDate(l.getRequestDate())
                .build();
    }
}
