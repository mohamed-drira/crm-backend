package com.crm.crmapp.repository;

import com.crm.crmapp.entity.Interaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InteractionRepository extends JpaRepository<Interaction, Long> {
    List<Interaction> findByContactId(Long contactId);
}
