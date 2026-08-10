package com.crm.crmapp.service;

import com.crm.crmapp.dto.request.PayrollRequest;
import com.crm.crmapp.dto.response.PayrollResponse;

import java.util.List;

public interface PayrollService {
    PayrollResponse generate(PayrollRequest request);
    List<PayrollResponse> getByEmployee(Long employeeId);
    List<PayrollResponse> getAll();
}
