package com.gd.store_application.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gd.store_application.dto.UserLoginDTO;
import com.gd.store_application.dto.UserRegistrationDTO;
import com.gd.store_application.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(UserController.class)
@AutoConfigureMockMvc(addFilters = false) // Ignore security for pure controller tests
class UserControllerTest {

    @Autowired private MockMvc mockMvc;

    @MockitoBean private UserService userService;

    @MockitoBean private com.gd.store_application.repository.ProductRepository productRepository;

    @Autowired private ObjectMapper objectMapper;

    @Test
    void testUserRegistration() throws Exception {
        UserRegistrationDTO dto = new UserRegistrationDTO("test@example.com", "password123");
        doNothing().when(userService).register(any(UserRegistrationDTO.class));

        mockMvc.perform(
                        post("/api/user/register")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated());

        verify(userService, times(1)).register(any(UserRegistrationDTO.class));
    }

    @Test
    void testUserLogin() throws Exception {
        UserLoginDTO dto = new UserLoginDTO("test@example.com", "password123");
        doNothing().when(userService).login(any(UserLoginDTO.class));

        mockMvc.perform(
                        post("/api/user/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Login Successful"));

        verify(userService, times(1)).login(any(UserLoginDTO.class));
    }
}
