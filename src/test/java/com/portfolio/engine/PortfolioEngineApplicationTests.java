package com.portfolio.engine;

import com.portfolio.engine.repository.ClientRepository;
import com.portfolio.engine.repository.HoldingRepository;
import com.portfolio.engine.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class PortfolioEngineApplicationTests {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ClientRepository clientRepository;

    @Autowired
    private HoldingRepository holdingRepository;

    @Test
    void contextLoadsAndSeedDataIsPresent() {
        assertThat(productRepository.count()).isEqualTo(8);
        assertThat(productRepository.findByTicker("EQLOW")).isPresent();
        assertThat(clientRepository.count()).isEqualTo(4);
        assertThat(holdingRepository.count()).isEqualTo(13);
    }
}
