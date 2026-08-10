package com.crm.crmapp.service;

import com.crm.crmapp.dto.request.EmployeeRequest;
import com.crm.crmapp.dto.response.EmployeeResponse;

import java.util.List;

public interface EmployeeService {
    EmployeeResponse create(EmployeeRequest request);
    EmployeeResponse update(Long id, EmployeeRequest request);
    EmployeeResponse getById(Long id);
    List<EmployeeResponse> getAll();
    List<EmployeeResponse> search(String keyword);
    void delete(Long id);
}
