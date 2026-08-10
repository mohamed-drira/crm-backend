package com.crm.crmapp.service.impl;

import com.crm.crmapp.dto.request.LoginRequest;
import com.crm.crmapp.dto.response.LoginResponse;
import com.crm.crmapp.security.CustomUserDetails;
import com.crm.crmapp.security.JwtUtil;
import com.crm.crmapp.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    @Override
    public LoginResponse login(LoginRequest request) {
        var authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));

        CustomUserDetails principal = (CustomUserDetails) authentication.getPrincipal();
        String role = principal.getUser().getRole().getName().name();
        String token = jwtUtil.generateToken(principal.getUsername(), role);

        return LoginResponse.builder()
                .token(token)
                .username(principal.getUsername())
                .role(role)
                .mustChangePassword(principal.getUser().isMustChangePassword())
                .build();
    }
}
