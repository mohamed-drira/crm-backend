package com.crm.crmapp.service;

import com.crm.crmapp.dto.request.InteractionRequest;
import com.crm.crmapp.dto.response.InteractionResponse;

import java.util.List;

public interface InteractionService {
    InteractionResponse create(InteractionRequest request);
    List<InteractionResponse> getByContact(Long contactId);
}
