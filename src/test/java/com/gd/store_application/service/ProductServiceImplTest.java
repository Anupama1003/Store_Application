package com.gd.store_application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

import com.gd.store_application.dto.ProductDTO;
import com.gd.store_application.model.Product;
import com.gd.store_application.repository.ProductRepository;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ProductServiceImplTest {

    @Mock private ProductRepository productRepository;

    @InjectMocks private ProductServiceImpl productService;

    @Test
    void testGetAllProducts() {
        // Arrange
        Product p1 = new Product();
        p1.setId(1L);
        p1.setTitle("Product 1");
        p1.setAvailable(10);
        p1.setPrice(new BigDecimal("100.00"));

        Product p2 = new Product();
        p2.setId(2L);
        p2.setTitle("Product 2");
        p2.setAvailable(5);
        p2.setPrice(new BigDecimal("50.00"));

        when(productRepository.findAll()).thenReturn(Arrays.asList(p1, p2));

        // Act
        List<ProductDTO> products = productService.getAllProducts();

        // Assert
        assertEquals(2, products.size());
        assertEquals("Product 1", products.get(0).title());
        assertEquals("Product 2", products.get(1).title());
        verify(productRepository, times(1)).findAll();
    }
}
