package com.crm.crmapp.service;

import com.crm.crmapp.dto.request.LeaveRequestDto;
import com.crm.crmapp.dto.response.LeaveRequestResponse;

import java.util.List;

public interface LeaveRequestService {
    LeaveRequestResponse create(LeaveRequestDto request);
    LeaveRequestResponse approve(Long id);
    LeaveRequestResponse reject(Long id);
    List<LeaveRequestResponse> getByEmployee(Long employeeId);
    List<LeaveRequestResponse> getAll();
}
