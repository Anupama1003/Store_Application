package com.gd.store_application.Integrationtest;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gd.store_application.dto.AddtoCartDTO;
import com.gd.store_application.dto.UserLoginDTO;
import com.gd.store_application.dto.UserRegistrationDTO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
public class CartIntegrationTest {

    @Autowired private MockMvc mockMvc;

    @Autowired private ObjectMapper objectMapper;

    @Test
    public void testCompleteCartFlow() throws Exception {

        UserRegistrationDTO registrationDTO =
                new UserRegistrationDTO("integration@test.com", "password123");

        mockMvc.perform(
                        post("/api/user/register")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(registrationDTO)))
                .andExpect(
                        status().is2xxSuccessful()); // Assuming your register endpoint returns 200
        // OK

        // verification(when regis
        UserLoginDTO loginDTO = new UserLoginDTO("integration@test.com", "password123");

        MvcResult loginResult =
                mockMvc.perform(
                                post("/api/user/login")
                                        .contentType(MediaType.APPLICATION_JSON)
                                        .content(objectMapper.writeValueAsString(loginDTO)))
                        .andExpect(status().is2xxSuccessful())
                        .andReturn();

        MockHttpSession session = (MockHttpSession) loginResult.getRequest().getSession();

        AddtoCartDTO addtoCartDTO = new AddtoCartDTO(1L, 2);

        mockMvc.perform(
                        post("/api/cart/addToCart/items")
                                .session(session) // based on the loginResult response
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(addtoCartDTO)))
                .andDo(print())
                .andExpect(status().is2xxSuccessful());

        mockMvc.perform(get("/api/cart/get").session(session))
                .andExpect(status().is2xxSuccessful())
                .andExpect(jsonPath("$.items").isArray())
                .andExpect(jsonPath("$.items[0].productId").value(1L))
                .andExpect(jsonPath("$.items[0].productTitle").value("Nail Gun"))
                .andExpect(jsonPath("$.items[0].quantity").value(2))
                .andExpect(jsonPath("$.items[0].pricePerUnit").value(23.95))
                .andExpect(jsonPath("$.subTotal").value(47.90));
    }
}
