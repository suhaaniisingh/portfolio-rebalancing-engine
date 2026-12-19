package com.portfolio.engine.repository;

import com.portfolio.engine.model.Holding;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface HoldingRepository extends JpaRepository<Holding, Long> {

    // Loads each holding's product in the same query, instead of one extra query per holding
    @EntityGraph(attributePaths = "product")
    List<Holding> findByClientId(Long clientId);

    Optional<Holding> findByClientIdAndProductId(Long clientId, Long productId);

    Optional<Holding> findByIdAndClientId(Long id, Long clientId);
}
