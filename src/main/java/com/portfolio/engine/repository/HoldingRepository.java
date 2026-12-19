package com.portfolio.engine.repository;

import com.portfolio.engine.model.Holding;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HoldingRepository extends JpaRepository<Holding, Long> {

    List<Holding> findByClientId(Long clientId);
}
