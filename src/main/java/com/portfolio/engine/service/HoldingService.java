package com.portfolio.engine.service;

import com.portfolio.engine.dto.AddHoldingRequest;
import com.portfolio.engine.dto.HoldingResponse;
import com.portfolio.engine.exception.ResourceNotFoundException;
import com.portfolio.engine.model.Client;
import com.portfolio.engine.model.Holding;
import com.portfolio.engine.model.Product;
import com.portfolio.engine.repository.HoldingRepository;
import com.portfolio.engine.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;

@Service
public class HoldingService {

    private final HoldingRepository holdingRepository;
    private final ProductRepository productRepository;
    private final ClientService clientService;

    public HoldingService(HoldingRepository holdingRepository,
                          ProductRepository productRepository,
                          ClientService clientService) {
        this.holdingRepository = holdingRepository;
        this.productRepository = productRepository;
        this.clientService = clientService;
    }

    /** Adds units of a product. If the client already holds it, the existing holding is topped up. */
    @Transactional
    public HoldingResponse addHolding(Long clientId, AddHoldingRequest request) {
        Client client = clientService.getClient(clientId);
        String ticker = request.ticker().trim().toUpperCase(Locale.ROOT);
        Product product = productRepository.findByTicker(ticker)
                .orElseThrow(() -> new ResourceNotFoundException("Product with ticker '" + ticker + "' not found"));

        // Safe without a rounding mode: @Digits(fraction = 4) already rejected anything finer
        BigDecimal quantity = request.quantity().setScale(4);

        Holding holding = holdingRepository.findByClientIdAndProductId(clientId, product.getId())
                .map(existing -> {
                    existing.setQuantity(existing.getQuantity().add(quantity));
                    return existing;
                })
                .orElseGet(() -> new Holding(client, product, quantity));

        return HoldingResponse.from(holdingRepository.save(holding));
    }

    @Transactional(readOnly = true)
    public List<HoldingResponse> getHoldings(Long clientId) {
        clientService.getClient(clientId); // 404 for an unknown client instead of an empty list
        return holdingRepository.findByClientId(clientId).stream().map(HoldingResponse::from).toList();
    }

    @Transactional
    public void deleteHolding(Long clientId, Long holdingId) {
        clientService.getClient(clientId);
        // Looking up by both ids means a holding can't be deleted through another client's URL
        Holding holding = holdingRepository.findByIdAndClientId(holdingId, clientId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Holding " + holdingId + " not found for client " + clientId));
        holdingRepository.delete(holding);
    }
}
