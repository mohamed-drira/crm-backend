package com.crm.crmapp.service;

import com.crm.crmapp.dto.request.InvoiceRequest;
import com.crm.crmapp.dto.response.InvoiceResponse;
import com.crm.crmapp.entity.enums.InvoiceStatus;

import java.util.List;

public interface InvoiceService {
    InvoiceResponse create(InvoiceRequest request);
    InvoiceResponse updateStatus(Long id, InvoiceStatus status);
    InvoiceResponse getById(Long id);
    List<InvoiceResponse> getAll();
}
