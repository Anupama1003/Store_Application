package com.gd.store_application.repository;

import static org.junit.jupiter.api.Assertions.*;

import com.gd.store_application.model.Order;
import com.gd.store_application.model.User;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

@DataJpaTest
class OrderRepositoryTest {

    @Autowired private OrderRepository orderRepository;

    @Autowired private UserRepository userRepository;

    @Test
    void testSaveAndFindOrder() {
        User user = new User();
        user.setEmail("buyer@example.com");
        user.setPassword("password123");

        user.setSalt("dummy_salt_123");

        user = userRepository.save(user);

        Order order = new Order();
        order.setUser(user);
        order.setOrderDate(LocalDateTime.now());
        order.setStatus("PLACED");
        order.setTotal(new BigDecimal("150.00"));
        order.setItems(new ArrayList<>());

        Order savedOrder = orderRepository.save(order);

        Optional<Order> foundOrder = orderRepository.findById(savedOrder.getId());

        assertTrue(foundOrder.isPresent());
        assertEquals("PLACED", foundOrder.get().getStatus());
        assertEquals(user.getId(), foundOrder.get().getUser().getId());

        assertEquals(0, new BigDecimal("150.00").compareTo(foundOrder.get().getTotal()));
    }
}
