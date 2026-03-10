package com.gd.store_application.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.gd.store_application.dto.OrderDTO;
import com.gd.store_application.service.OrderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(OrderController.class)
@AutoConfigureMockMvc(addFilters = false)
class OrderControllerTest {

    @Autowired private MockMvc mockMvc;

    @MockitoBean private OrderService orderService;

    @MockitoBean private com.gd.store_application.repository.ProductRepository productRepository;

    @Test
    void testCheckout() throws Exception {
        OrderDTO orderDTO =
                new OrderDTO(100L, "PLACED", "Your order has been placed successfully!");
        when(orderService.checkout(any())).thenReturn(orderDTO);

        mockMvc.perform(post("/api/orders/checkout"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.orderId").value(100L))
                .andExpect(jsonPath("$.status").value("PLACED"))
                .andExpect(jsonPath("$.message").value("Your order has been placed successfully!"));

        verify(orderService, times(1)).checkout(any());
    }
}
