package com.crm.crmapp.service.impl;

import com.crm.crmapp.dto.request.PayrollRequest;
import com.crm.crmapp.dto.response.PayrollResponse;
import com.crm.crmapp.entity.Employee;
import com.crm.crmapp.entity.Payroll;
import com.crm.crmapp.exception.BusinessRuleException;
import com.crm.crmapp.exception.ResourceNotFoundException;
import com.crm.crmapp.repository.EmployeeRepository;
import com.crm.crmapp.repository.PayrollRepository;
import com.crm.crmapp.service.PayrollService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Payroll calculation: netSalary = baseSalary + bonuses + (overtimeHours * hourlyOvertimeRate) - deductions.
 * A simple flat overtime rate (1.5x of baseSalary/173h) is used as a placeholder for the real
 * collective-bargaining formula, which should be plugged in during the Phase 2 backend sprint.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class PayrollServiceImpl implements PayrollService {

    private static final double MONTHLY_HOURS = 173.0;
    private static final double OVERTIME_MULTIPLIER = 1.5;

    private final PayrollRepository payrollRepository;
    private final EmployeeRepository employeeRepository;

    @Override
    public PayrollResponse generate(PayrollRequest request) {
        Employee employee = employeeRepository.findById(request.getEmployeeId())
                .orElseThrow(() -> ResourceNotFoundException.of("Employee", request.getEmployeeId()));

        payrollRepository.findByEmployeeIdAndMonthAndYear(request.getEmployeeId(), request.getMonth(), request.getYear())
                .ifPresent(p -> {
                    throw new BusinessRuleException("Payroll already generated for this employee/month/year");
                });

        double baseSalary = employee.getBaseSalary() != null ? employee.getBaseSalary() : 0.0;
        double bonuses = request.getBonuses() != null ? request.getBonuses() : 0.0;
        double deductions = request.getDeductions() != null ? request.getDeductions() : 0.0;
        double overtimeHours = request.getOvertimeHours() != null ? request.getOvertimeHours() : 0.0;

        double hourlyRate = baseSalary / MONTHLY_HOURS;
        double overtimePay = overtimeHours * hourlyRate * OVERTIME_MULTIPLIER;
        double netSalary = baseSalary + bonuses + overtimePay - deductions;

        Payroll payroll = Payroll.builder()
                .employee(employee)
                .month(request.getMonth())
                .year(request.getYear())
                .baseSalary(baseSalary)
                .bonuses(bonuses)
                .deductions(deductions)
                .overtimeHours(overtimeHours)
                .netSalary(netSalary)
                .build();

        return toResponse(payrollRepository.save(payroll));
    }

    @Override
    @Transactional(readOnly = true)
    public List<PayrollResponse> getByEmployee(Long employeeId) {
        return payrollRepository.findByEmployeeId(employeeId).stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<PayrollResponse> getAll() {
        return payrollRepository.findAll().stream().map(this::toResponse).toList();
    }

    private PayrollResponse toResponse(Payroll p) {
        return PayrollResponse.builder()
                .id(p.getId())
                .employeeId(p.getEmployee().getId())
                .employeeName(p.getEmployee().getFirstName() + " " + p.getEmployee().getLastName())
                .month(p.getMonth())
                .year(p.getYear())
                .baseSalary(p.getBaseSalary())
                .bonuses(p.getBonuses())
                .deductions(p.getDeductions())
                .overtimeHours(p.getOvertimeHours())
                .netSalary(p.getNetSalary())
                .generatedDate(p.getGeneratedDate())
                .build();
    }
}
