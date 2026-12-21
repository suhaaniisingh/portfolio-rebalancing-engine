package com.portfolio.engine.service;

import com.portfolio.engine.dto.AuditEntryResponse;
import com.portfolio.engine.repository.AuditEntryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AuditService {

    private final ClientService clientService;
    private final AuditEntryRepository auditEntryRepository;

    public AuditService(ClientService clientService, AuditEntryRepository auditEntryRepository) {
        this.clientService = clientService;
        this.auditEntryRepository = auditEntryRepository;
    }

    /** Newest first. 404 if the client doesn't exist; an empty list if nothing has been executed yet. */
    @Transactional(readOnly = true)
    public List<AuditEntryResponse> getAuditLog(Long clientId) {
        clientService.getClient(clientId);
        return auditEntryRepository.findByClientIdOrderByCreatedAtDescIdDesc(clientId).stream()
                .map(AuditEntryResponse::from)
                .toList();
    }
}
