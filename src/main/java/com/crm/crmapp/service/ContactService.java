package com.crm.crmapp.service;

import com.crm.crmapp.dto.request.ContactRequest;
import com.crm.crmapp.dto.response.ContactResponse;

import java.util.List;

public interface ContactService {
    ContactResponse create(ContactRequest request);
    ContactResponse update(Long id, ContactRequest request);
    ContactResponse getById(Long id);
    List<ContactResponse> getAll();
    List<ContactResponse> search(String keyword);
    void delete(Long id);
}
