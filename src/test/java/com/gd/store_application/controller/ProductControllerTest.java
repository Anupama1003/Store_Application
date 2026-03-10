package com.gd.store_application.controller;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.gd.store_application.dto.ProductDTO;
import com.gd.store_application.service.ProductService;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ProductController.class)
@AutoConfigureMockMvc(addFilters = false)
class ProductControllerTest {

    @Autowired private MockMvc mockMvc;

    @MockitoBean private ProductService productService;

    @MockitoBean private com.gd.store_application.repository.ProductRepository productRepository;

    @Test
    void testGetAllProducts() throws Exception {
        ProductDTO p1 = new ProductDTO(1L, "p1", 10, new BigDecimal("10.00"));
        ProductDTO p2 = new ProductDTO(2L, "p2", 5, new BigDecimal("20.00"));
        List<ProductDTO> products = Arrays.asList(p1, p2);

        when(productService.getAllProducts()).thenReturn(products);

        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].title").value("p1"))
                .andExpect(jsonPath("$[1].title").value("p2"));

        verify(productService, times(1)).getAllProducts();
    }
}
