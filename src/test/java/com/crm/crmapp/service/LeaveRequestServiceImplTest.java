package com.crm.crmapp.service;

import com.crm.crmapp.dto.request.LeaveRequestDto;
import com.crm.crmapp.dto.response.LeaveRequestResponse;
import com.crm.crmapp.entity.Employee;
import com.crm.crmapp.entity.LeaveRequest;
import com.crm.crmapp.entity.enums.LeaveStatus;
import com.crm.crmapp.exception.BusinessRuleException;
import com.crm.crmapp.exception.ResourceNotFoundException;
import com.crm.crmapp.repository.EmployeeRepository;
import com.crm.crmapp.repository.LeaveRequestRepository;
import com.crm.crmapp.service.impl.LeaveRequestServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LeaveRequestServiceImplTest {

    @Mock
    private LeaveRequestRepository leaveRequestRepository;

    @Mock
    private EmployeeRepository employeeRepository;

    @InjectMocks
    private LeaveRequestServiceImpl leaveRequestService;

    private Employee employee;

    @BeforeEach
    void setUp() {
        employee = Employee.builder().id(1L).firstName("Sara").lastName("Bennani").email("sara@example.com").build();
    }

    @Test
    void create_shouldThrowBusinessRuleException_whenEndDateBeforeStartDate() {
        LeaveRequestDto request = LeaveRequestDto.builder()
                .employeeId(1L)
                .startDate(LocalDate.of(2026, 8, 20))
                .endDate(LocalDate.of(2026, 8, 10))
                .reason("Vacation")
                .build();

        assertThatThrownBy(() -> leaveRequestService.create(request))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("End date");

        verifyNoInteractions(employeeRepository);
    }

    @Test
    void create_shouldPersistAsPending_whenDatesAreValid() {
        LeaveRequestDto request = LeaveRequestDto.builder()
                .employeeId(1L)
                .startDate(LocalDate.of(2026, 8, 10))
                .endDate(LocalDate.of(2026, 8, 20))
                .reason("Vacation")
                .build();

        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));
        when(leaveRequestRepository.save(any(LeaveRequest.class))).thenAnswer(inv -> {
            LeaveRequest lr = inv.getArgument(0);
            lr.setId(10L);
            return lr;
        });

        LeaveRequestResponse response = leaveRequestService.create(request);

        assertThat(response.getStatus()).isEqualTo(LeaveStatus.PENDING);
        assertThat(response.getEmployeeName()).isEqualTo("Sara Bennani");
    }

    @Test
    void approve_shouldSetStatusApproved() {
        LeaveRequest leave = LeaveRequest.builder().id(10L).employee(employee)
                .startDate(LocalDate.now()).endDate(LocalDate.now().plusDays(1))
                .status(LeaveStatus.PENDING).build();

        when(leaveRequestRepository.findById(10L)).thenReturn(Optional.of(leave));
        when(leaveRequestRepository.save(any(LeaveRequest.class))).thenAnswer(inv -> inv.getArgument(0));

        LeaveRequestResponse response = leaveRequestService.approve(10L);

        assertThat(response.getStatus()).isEqualTo(LeaveStatus.APPROVED);
    }

    @Test
    void approve_shouldThrowResourceNotFoundException_whenLeaveDoesNotExist() {
        when(leaveRequestRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> leaveRequestService.approve(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
