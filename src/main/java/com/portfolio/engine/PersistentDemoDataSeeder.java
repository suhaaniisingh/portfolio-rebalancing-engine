package com.portfolio.engine;

import com.portfolio.engine.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;

/**
 * Only active with the "persistent" profile. Loads the demo data the first time the file
 * database is created, and never again, so executed trades and the audit log survive restarts.
 * (The default in-memory setup doesn't need this: Spring runs data.sql on every fresh start.)
 */
@Component
@Profile("persistent")
class PersistentDemoDataSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(PersistentDemoDataSeeder.class);

    private final ProductRepository productRepository;
    private final DataSource dataSource;

    PersistentDemoDataSeeder(ProductRepository productRepository, DataSource dataSource) {
        this.productRepository = productRepository;
        this.dataSource = dataSource;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (productRepository.count() > 0) {
            log.info("Persistent database already has data; skipping demo seed");
            return;
        }
        new ResourceDatabasePopulator(new ClassPathResource("data.sql")).execute(dataSource);
        log.info("Seeded empty persistent database with demo data");
    }
}
