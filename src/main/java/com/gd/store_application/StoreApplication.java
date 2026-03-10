package com.gd.store_application;

import com.gd.store_application.model.Product;
import com.gd.store_application.repository.ProductRepository;
import java.math.BigDecimal;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class StoreApplication {

    public static void main(String[] args) {
        SpringApplication.run(StoreApplication.class, args);
    }

    @Bean
    CommandLineRunner initDatabase(ProductRepository productRepository) {
        return args -> {
            productRepository.save(new Product("Nail Gun", 8, new BigDecimal("23.95")));
            productRepository.save(new Product("Hammer", 25, new BigDecimal("12.50")));
            productRepository.save(new Product("Screwdriver Set", 15, new BigDecimal("19.99")));
        };
    }
}
