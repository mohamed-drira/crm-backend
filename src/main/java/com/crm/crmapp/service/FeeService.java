package com.crm.crmapp.service;

import com.crm.crmapp.dto.request.FeeRequest;
import com.crm.crmapp.dto.response.FeeResponse;

import java.util.List;

public interface FeeService {
    FeeResponse create(FeeRequest request);
    List<FeeResponse> getByEmployee(Long employeeId);
    List<FeeResponse> getAll();
}
