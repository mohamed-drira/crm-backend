package com.crm.crmapp.service;

import com.crm.crmapp.dto.request.PayrollRequest;
import com.crm.crmapp.dto.response.PayrollResponse;
import com.crm.crmapp.entity.Employee;
import com.crm.crmapp.entity.Payroll;
import com.crm.crmapp.exception.BusinessRuleException;
import com.crm.crmapp.repository.EmployeeRepository;
import com.crm.crmapp.repository.PayrollRepository;
import com.crm.crmapp.service.impl.PayrollServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PayrollServiceImplTest {

    @Mock
    private PayrollRepository payrollRepository;

    @Mock
    private EmployeeRepository employeeRepository;

    @InjectMocks
    private PayrollServiceImpl payrollService;

    private Employee employee;

    @BeforeEach
    void setUp() {
        employee = Employee.builder().id(1L).firstName("Youssef").lastName("Tazi")
                .email("youssef@example.com").baseSalary(8650.0).build();
    }

    @Test
    void generate_shouldThrow_whenPayrollAlreadyExistsForMonth() {
        PayrollRequest request = PayrollRequest.builder().employeeId(1L).month(8).year(2026).build();

        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));
        when(payrollRepository.findByEmployeeIdAndMonthAndYear(1L, 8, 2026))
                .thenReturn(Optional.of(new Payroll()));

        assertThatThrownBy(() -> payrollService.generate(request))
                .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void generate_shouldComputeNetSalary_withBonusesDeductionsAndOvertime() {
        // baseSalary=8650, hourlyRate=8650/173=50, 10h overtime *1.5 = 750
        PayrollRequest request = PayrollRequest.builder()
                .employeeId(1L).month(8).year(2026)
                .bonuses(500.0).deductions(200.0).overtimeHours(10.0)
                .build();

        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));
        when(payrollRepository.findByEmployeeIdAndMonthAndYear(1L, 8, 2026)).thenReturn(Optional.empty());
        when(payrollRepository.save(any(Payroll.class))).thenAnswer(inv -> {
            Payroll p = inv.getArgument(0);
            p.setId(100L);
            return p;
        });

        PayrollResponse response = payrollService.generate(request);

        // 8650 + 500 + 750 - 200 = 9700
        assertThat(response.getNetSalary()).isCloseTo(9700.0, within(0.01));
        assertThat(response.getEmployeeName()).isEqualTo("Youssef Tazi");
    }
}
