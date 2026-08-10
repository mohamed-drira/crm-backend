package com.crm.crmapp.service.impl;

import com.crm.crmapp.dto.request.InvoiceRequest;
import com.crm.crmapp.dto.response.InvoiceResponse;
import com.crm.crmapp.entity.Contact;
import com.crm.crmapp.entity.Invoice;
import com.crm.crmapp.entity.enums.InvoiceStatus;
import com.crm.crmapp.exception.ResourceNotFoundException;
import com.crm.crmapp.repository.ContactRepository;
import com.crm.crmapp.repository.InvoiceRepository;
import com.crm.crmapp.service.InvoiceService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Year;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class InvoiceServiceImpl implements InvoiceService {

    private final InvoiceRepository invoiceRepository;
    private final ContactRepository contactRepository;

    @Override
    public InvoiceResponse create(InvoiceRequest request) {
        Contact contact = contactRepository.findById(request.getContactId())
                .orElseThrow(() -> ResourceNotFoundException.of("Contact", request.getContactId()));

        Invoice invoice = Invoice.builder()
                .invoiceNumber(generateInvoiceNumber())
                .contact(contact)
                .issueDate(request.getIssueDate())
                .dueDate(request.getDueDate())
                .amount(request.getAmount())
                .status(InvoiceStatus.DRAFT)
                .build();

        return toResponse(invoiceRepository.save(invoice));
    }

    @Override
    public InvoiceResponse updateStatus(Long id, InvoiceStatus status) {
        Invoice invoice = findEntity(id);
        invoice.setStatus(status);
        return toResponse(invoiceRepository.save(invoice));
    }

    @Override
    @Transactional(readOnly = true)
    public InvoiceResponse getById(Long id) {
        return toResponse(findEntity(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<InvoiceResponse> getAll() {
        return invoiceRepository.findAll().stream().map(this::toResponse).toList();
    }

    private String generateInvoiceNumber() {
        long count = invoiceRepository.count() + 1;
        return "INV-" + Year.now().getValue() + "-" + String.format("%05d", count);
    }

    private Invoice findEntity(Long id) {
        return invoiceRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Invoice", id));
    }

    private InvoiceResponse toResponse(Invoice i) {
        return InvoiceResponse.builder()
                .id(i.getId())
                .invoiceNumber(i.getInvoiceNumber())
                .contactId(i.getContact().getId())
                .contactName(i.getContact().getFirstName() + " " + i.getContact().getLastName())
                .issueDate(i.getIssueDate())
                .dueDate(i.getDueDate())
                .amount(i.getAmount())
                .status(i.getStatus())
                .build();
    }
}
