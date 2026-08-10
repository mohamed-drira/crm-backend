package com.crm.crmapp.service;

import com.crm.crmapp.dto.request.LoginRequest;
import com.crm.crmapp.dto.response.LoginResponse;

public interface AuthService {
    LoginResponse login(LoginRequest request);
}
