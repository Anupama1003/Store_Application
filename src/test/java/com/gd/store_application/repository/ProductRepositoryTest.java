package com.gd.store_application.repository;

import static org.junit.jupiter.api.Assertions.*;

import com.gd.store_application.model.Product;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

@DataJpaTest
class ProductRepositoryTest {

    @Autowired private ProductRepository productRepository;

    @Test
    void testSaveAndFindProduct() {
        // Arrange
        Product product = new Product();
        product.setTitle("Test Product");
        product.setPrice(new BigDecimal("99.99"));
        product.setAvailable(10);
        Product savedProduct = productRepository.save(product);

        // Act
        Optional<Product> foundProduct = productRepository.findById(savedProduct.getId());

        // Assert
        assertTrue(foundProduct.isPresent());
        assertEquals("Test Product", foundProduct.get().getTitle());
        assertEquals(new BigDecimal("99.99"), foundProduct.get().getPrice());
        assertEquals(10, foundProduct.get().getAvailable());
    }
}
