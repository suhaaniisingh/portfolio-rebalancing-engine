package com.portfolio.engine.service;

import com.portfolio.engine.dto.ClientResponse;
import com.portfolio.engine.dto.CreateClientRequest;
import com.portfolio.engine.exception.ResourceNotFoundException;
import com.portfolio.engine.model.Client;
import com.portfolio.engine.repository.ClientRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ClientService {

    private final ClientRepository clientRepository;

    public ClientService(ClientRepository clientRepository) {
        this.clientRepository = clientRepository;
    }

    @Transactional
    public ClientResponse create(CreateClientRequest request) {
        Client client = clientRepository.save(new Client(request.name().trim(), request.riskProfile()));
        return ClientResponse.from(client);
    }

    @Transactional(readOnly = true)
    public List<ClientResponse> findAll() {
        return clientRepository.findAll().stream().map(ClientResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public ClientResponse findById(Long id) {
        return ClientResponse.from(getClient(id));
    }

    /** For other services that need the entity itself. Throws 404 if the client doesn't exist. */
    @Transactional(readOnly = true)
    public Client getClient(Long id) {
        return clientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Client " + id + " not found"));
    }
}
