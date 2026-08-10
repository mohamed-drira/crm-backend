package com.crm.crmapp.controller;

import com.crm.crmapp.dto.request.InteractionRequest;
import com.crm.crmapp.dto.response.InteractionResponse;
import com.crm.crmapp.service.InteractionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/interactions")
@RequiredArgsConstructor
public class InteractionController {

    private final InteractionService interactionService;

    @PostMapping
    public ResponseEntity<InteractionResponse> create(@Valid @RequestBody InteractionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(interactionService.create(request));
    }

    @GetMapping("/contact/{contactId}")
    public ResponseEntity<List<InteractionResponse>> getByContact(@PathVariable Long contactId) {
        return ResponseEntity.ok(interactionService.getByContact(contactId));
    }
}
