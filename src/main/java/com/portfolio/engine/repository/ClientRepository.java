package com.portfolio.engine.repository;

import com.portfolio.engine.model.Client;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClientRepository extends JpaRepository<Client, Long> {
}
