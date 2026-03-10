package com.gd.store_application.controller;

import com.gd.store_application.dto.OrderDTO;
import com.gd.store_application.model.Cart;
import com.gd.store_application.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.support.SessionStatus;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@SessionAttributes("ShoppingCart")
public class OrderController {

    private final OrderService orderService;

    @ModelAttribute("ShoppingCart")
    public Cart initializeCart() {
        return new Cart();
    }

    @PostMapping("/checkout")
    public ResponseEntity<OrderDTO> checkout(
            @ModelAttribute("ShoppingCart") Cart cart, SessionStatus sessionStatus) {

        OrderDTO orderDTO = orderService.checkout(cart);

        sessionStatus.setComplete();

        return ResponseEntity.status(HttpStatus.CREATED).body(orderDTO);
    }
}
