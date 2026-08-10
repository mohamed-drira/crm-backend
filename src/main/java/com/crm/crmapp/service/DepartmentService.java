package com.crm.crmapp.service;

import com.crm.crmapp.dto.request.DepartmentRequest;
import com.crm.crmapp.dto.response.DepartmentResponse;

import java.util.List;

public interface DepartmentService {
    DepartmentResponse create(DepartmentRequest request);
    DepartmentResponse update(Long id, DepartmentRequest request);
    List<DepartmentResponse> getAll();
    DepartmentResponse getById(Long id);
    void delete(Long id);
}
