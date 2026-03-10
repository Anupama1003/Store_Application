package com.gd.store_application.service;

import com.gd.store_application.dto.OrderDTO;
import com.gd.store_application.exceptions.InsufficientStockException;
import com.gd.store_application.exceptions.ResourceNotFoundException;
import com.gd.store_application.model.*;
import com.gd.store_application.repository.OrderRepository;
import com.gd.store_application.repository.ProductRepository;
import com.gd.store_application.repository.UserRepository;
import jakarta.transaction.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public OrderDTO checkout(Cart cart) {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getPrincipal())) {
            throw new IllegalStateException("User is not authenticated.");
        }

        String userEmail = (String) authentication.getPrincipal();

        User user =
                userRepository
                        .findByEmail(userEmail)
                        .orElseThrow(
                                () ->
                                        new ResourceNotFoundException(
                                                "User not found for email: " + userEmail));

        if (cart.getCartItem().isEmpty()) {
            throw new IllegalStateException("Cart is empty.");
        }

        Order order = new Order();
        order.setUser(user);
        order.setOrderDate(LocalDateTime.now());
        order.setStatus("PLACED");

        List<OrderItem> orderItems = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;

        for (CartItem cartItem : cart.getCartItem().values()) {
            Product product =
                    productRepository
                            .findById(cartItem.getId())
                            .orElseThrow(
                                    () ->
                                            new ResourceNotFoundException(
                                                    "Product not found during checkout: "
                                                            + cartItem.getId()));

            if (product.getAvailable() < cartItem.getQuantity()) {
                throw new InsufficientStockException(
                        "Insufficient stock for: " + product.getTitle());
            }

            product.setAvailable(product.getAvailable() - cartItem.getQuantity());
            productRepository.save(product);

            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProduct(product);
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setPriceAtPurchase(product.getPrice());
            orderItems.add(orderItem);

            total =
                    total.add(
                            product.getPrice()
                                    .multiply(BigDecimal.valueOf(cartItem.getQuantity())));
        }

        order.setItems(orderItems);
        order.setTotal(total);
        Order savedOrder = orderRepository.save(order);

        return new OrderDTO(
                savedOrder.getId(),
                savedOrder.getStatus(),
                "Your order has been placed successfully!");
    }
}
