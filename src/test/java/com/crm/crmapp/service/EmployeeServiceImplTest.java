package com.crm.crmapp.service;

import com.crm.crmapp.dto.request.EmployeeRequest;
import com.crm.crmapp.dto.response.EmployeeResponse;
import com.crm.crmapp.entity.Department;
import com.crm.crmapp.entity.Employee;
import com.crm.crmapp.exception.BusinessRuleException;
import com.crm.crmapp.exception.ResourceNotFoundException;
import com.crm.crmapp.repository.DepartmentRepository;
import com.crm.crmapp.repository.EmployeeRepository;
import com.crm.crmapp.service.impl.EmployeeServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceImplTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private DepartmentRepository departmentRepository;

    @InjectMocks
    private EmployeeServiceImpl employeeService;

    private EmployeeRequest validRequest;

    @BeforeEach
    void setUp() {
        validRequest = EmployeeRequest.builder()
                .firstName("Amine")
                .lastName("El Idrissi")
                .email("amine.elidrissi@example.com")
                .phone("0600000000")
                .position("Developer")
                .departmentId(null)
                .hireDate(LocalDate.of(2024, 1, 15))
                .baseSalary(8000.0)
                .build();
    }

    @Test
    void create_shouldSaveAndReturnEmployee_whenEmailIsUnique() {
        when(employeeRepository.existsByEmail(validRequest.getEmail())).thenReturn(false);
        when(employeeRepository.save(any(Employee.class))).thenAnswer(invocation -> {
            Employee e = invocation.getArgument(0);
            e.setId(1L);
            return e;
        });

        EmployeeResponse response = employeeService.create(validRequest);

        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getFirstName()).isEqualTo("Amine");
        assertThat(response.getEmail()).isEqualTo("amine.elidrissi@example.com");
        verify(employeeRepository, times(1)).save(any(Employee.class));
    }

    @Test
    void create_shouldThrowBusinessRuleException_whenEmailAlreadyExists() {
        when(employeeRepository.existsByEmail(validRequest.getEmail())).thenReturn(true);

        assertThatThrownBy(() -> employeeService.create(validRequest))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining(validRequest.getEmail());

        verify(employeeRepository, never()).save(any());
    }

    @Test
    void create_shouldAttachDepartment_whenDepartmentIdProvided() {
        validRequest.setDepartmentId(5L);
        Department dept = Department.builder().id(5L).name("IT").build();

        when(employeeRepository.existsByEmail(anyString())).thenReturn(false);
        when(departmentRepository.findById(5L)).thenReturn(Optional.of(dept));
        when(employeeRepository.save(any(Employee.class))).thenAnswer(inv -> inv.getArgument(0));

        EmployeeResponse response = employeeService.create(validRequest);

        assertThat(response.getDepartmentId()).isEqualTo(5L);
        assertThat(response.getDepartmentName()).isEqualTo("IT");
    }

    @Test
    void create_shouldThrowResourceNotFound_whenDepartmentDoesNotExist() {
        validRequest.setDepartmentId(99L);
        when(employeeRepository.existsByEmail(anyString())).thenReturn(false);
        when(departmentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> employeeService.create(validRequest))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void getById_shouldThrowResourceNotFoundException_whenEmployeeDoesNotExist() {
        when(employeeRepository.findById(42L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> employeeService.getById(42L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("42");
    }

    @Test
    void getAll_shouldReturnMappedResponses() {
        Employee e1 = Employee.builder().id(1L).firstName("A").lastName("B").email("a@b.com").build();
        Employee e2 = Employee.builder().id(2L).firstName("C").lastName("D").email("c@d.com").build();
        when(employeeRepository.findAll()).thenReturn(List.of(e1, e2));

        List<EmployeeResponse> result = employeeService.getAll();

        assertThat(result).hasSize(2);
        assertThat(result).extracting(EmployeeResponse::getEmail).containsExactly("a@b.com", "c@d.com");
    }

    @Test
    void delete_shouldThrowResourceNotFoundException_whenEmployeeDoesNotExist() {
        when(employeeRepository.existsById(7L)).thenReturn(false);

        assertThatThrownBy(() -> employeeService.delete(7L))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(employeeRepository, never()).deleteById(any());
    }

    @Test
    void delete_shouldCallRepository_whenEmployeeExists() {
        when(employeeRepository.existsById(7L)).thenReturn(true);

        employeeService.delete(7L);

        verify(employeeRepository, times(1)).deleteById(7L);
    }
}
