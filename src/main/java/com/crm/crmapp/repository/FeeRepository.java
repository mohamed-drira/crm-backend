package com.crm.crmapp.repository;

import com.crm.crmapp.entity.Fee;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FeeRepository extends JpaRepository<Fee, Long> {
    List<Fee> findByEmployeeId(Long employeeId);
    List<Fee> findByContactId(Long contactId);
}
