package com.gd.store_application.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gd.store_application.dto.AddtoCartDTO;
import com.gd.store_application.dto.CartDTO;
import com.gd.store_application.dto.CartItemDTO;
import com.gd.store_application.service.CartService;
import java.math.BigDecimal;
import java.util.Collections;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(CartController.class)
@AutoConfigureMockMvc(addFilters = false)
class CartControllerTest {

    @Autowired private MockMvc mockMvc;

    @MockitoBean private CartService cartService;

    @MockitoBean private com.gd.store_application.repository.ProductRepository productRepository;

    @Autowired private ObjectMapper objectMapper;

    @Test
    void testAddToCart() throws Exception {
        AddtoCartDTO dto = new AddtoCartDTO(1L, 2);
        doNothing().when(cartService).addToCart(any(AddtoCartDTO.class), any());

        mockMvc.perform(
                        post("/api/cart/addToCart/items")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk());

        verify(cartService, times(1)).addToCart(any(AddtoCartDTO.class), any());
    }

    @Test
    void testGetCart() throws Exception {
        CartItemDTO item = new CartItemDTO(1, 1L, "Product", 2, new BigDecimal("10.00"));
        CartDTO cartDTO = new CartDTO(Collections.singletonList(item), new BigDecimal("20.00"));
        when(cartService.getCart(any())).thenReturn(cartDTO);

        mockMvc.perform(get("/api/cart/get"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.subTotal").value(20.00))
                .andExpect(jsonPath("$.items.length()").value(1));

        verify(cartService, times(1)).getCart(any());
    }

    @Test
    void testRemoveItem() throws Exception {
        mockMvc.perform(delete("/api/cart/items/delete/{productId}", 1L))
                .andExpect(status().isOk());
    }

    @Test
    void testUpdateCart() throws Exception {
        AddtoCartDTO dto = new AddtoCartDTO(1L, 5);

        // RECTIFIED: Wrapped 'dto' in 'eq()' so both arguments use matchers
        doNothing().when(cartService).updateCart(eq(dto), any());

        mockMvc.perform(
                        put("/api/cart/items/update", 1L)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk());

        // RECTIFIED: Wrapped 'dto' in 'eq()' here as well
        verify(cartService, times(1)).updateCart(eq(dto), any());
    }
}
