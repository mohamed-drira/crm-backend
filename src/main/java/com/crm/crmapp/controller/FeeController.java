package com.crm.crmapp.controller;

import com.crm.crmapp.dto.request.FeeRequest;
import com.crm.crmapp.dto.response.FeeResponse;
import com.crm.crmapp.service.FeeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/fees")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN')")
public class FeeController {

    private final FeeService feeService;

    @PostMapping
    public ResponseEntity<FeeResponse> create(@Valid @RequestBody FeeRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(feeService.create(request));
    }

    @GetMapping("/employee/{employeeId}")
    public ResponseEntity<List<FeeResponse>> getByEmployee(@PathVariable Long employeeId) {
        return ResponseEntity.ok(feeService.getByEmployee(employeeId));
    }

    @GetMapping
    public ResponseEntity<List<FeeResponse>> getAll() {
        return ResponseEntity.ok(feeService.getAll());
    }
}
