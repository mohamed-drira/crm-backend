package com.crm.crmapp.repository;

import com.crm.crmapp.entity.Invoice;
import com.crm.crmapp.entity.enums.InvoiceStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {
    Optional<Invoice> findByInvoiceNumber(String invoiceNumber);
    List<Invoice> findByContactId(Long contactId);
    List<Invoice> findByStatus(InvoiceStatus status);
}
