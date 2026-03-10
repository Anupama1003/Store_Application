package com.gd.store_application.controller;

import com.gd.store_application.dto.AddtoCartDTO;
import com.gd.store_application.dto.CartDTO;
import com.gd.store_application.model.Cart;
import com.gd.store_application.service.CartService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
@SessionAttributes("ShoppingCart")
public class CartController {

    private final CartService cartService;

    @ModelAttribute("ShoppingCart")
    public Cart initializeCart() {
        log.info("Creating the cart");
        return new Cart();
    }

    @PostMapping("/addToCart/items")
    public ResponseEntity<Void> addToCart(
            @Valid @RequestBody AddtoCartDTO addtoCartDTO,
            @ModelAttribute("ShoppingCart") Cart cart) {

        log.info("Adding items to cart");
        cartService.addToCart(addtoCartDTO, cart);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/get")
    public ResponseEntity<CartDTO> getCart(@ModelAttribute("ShoppingCart") Cart cart) {
        return ResponseEntity.ok(cartService.getCart(cart));
    }

    @DeleteMapping("/items/delete/{productId}")
    public ResponseEntity<Void> removeItem(
            @PathVariable Long productId, @ModelAttribute("ShoppingCart") Cart cart) {

        cartService.removeFromCart(productId, cart);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/items/update")
    public ResponseEntity<Void> updatecart(
            @Valid @RequestBody AddtoCartDTO addtoCartDTO,
            @ModelAttribute("ShoppingCart") Cart cart) {

        cartService.updateCart(addtoCartDTO, cart);
        return ResponseEntity.ok().build();
    }
}
