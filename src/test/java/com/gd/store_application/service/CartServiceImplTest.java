package com.gd.store_application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

import com.gd.store_application.dto.AddtoCartDTO;
import com.gd.store_application.dto.CartDTO;
import com.gd.store_application.exceptions.InsufficientStockException;
import com.gd.store_application.exceptions.ResourceNotFoundException;
import com.gd.store_application.model.Cart;
import com.gd.store_application.model.CartItem;
import com.gd.store_application.model.Product;
import com.gd.store_application.repository.ProductRepository;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CartServiceImplTest {

    @Mock private ProductRepository productRepository;

    // REMOVED: HttpSession session mock

    @InjectMocks private CartServiceImpl cartService;

    // REMOVED: CART_SESSION_KEY

    private Cart cart;

    @BeforeEach
    void setUp() {
        // Just create a plain Java object! No web session needed.
        cart = new Cart();
    }

    @Test
    void testAddToCart_Success() {
        Product product = new Product();
        product.setId(1L);
        product.setTitle("Test Product");
        product.setPrice(new BigDecimal("10.00"));
        product.setAvailable(50);

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        AddtoCartDTO dto = new AddtoCartDTO(1L, 5);

        // Pass the 'cart' directly instead of 'session'
        cartService.addToCart(dto, cart);

        assertEquals(1, cart.getCartItem().size());
        assertEquals(5, cart.getCartItem().get(1L).getQuantity());
    }

    @Test
    void testAddToCart_InsufficientStock() {
        Product product = new Product();
        product.setId(1L);
        product.setAvailable(2);

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        AddtoCartDTO dto = new AddtoCartDTO(1L, 5);

        // Pass the 'cart' directly
        assertThrows(InsufficientStockException.class, () -> cartService.addToCart(dto, cart));
    }

    @Test
    void testRemoveFromCart_Success() {
        CartItem cartItem = new CartItem(1L, "Test Product", 5, new BigDecimal("10.00"));
        cart.getCartItem().put(1L, cartItem);

        // Pass the 'cart' directly
        cartService.removeFromCart(1L, cart);

        assertEquals(0, cart.getCartItem().size());
    }

    @Test
    void testRemoveFromCart_ProductNotFound() {
        // Pass the 'cart' directly
        assertThrows(ResourceNotFoundException.class, () -> cartService.removeFromCart(99L, cart));
    }

    // --- Added Tests for the remaining methods ---

    @Test
    void testGetCart_Success() {
        CartItem cartItem = new CartItem(1L, "Test Product", 2, new BigDecimal("10.00"));
        cart.getCartItem().put(1L, cartItem);

        CartDTO cartDTO = cartService.getCart(cart);

        assertEquals(1, cartDTO.items().size());
        assertEquals(new BigDecimal("20.00"), cartDTO.subTotal());
    }

    @Test
    void testUpdateCart_Success() {
        // 1. Put an existing item in the cart
        CartItem cartItem = new CartItem(1L, "Test Product", 2, new BigDecimal("10.00"));
        cart.getCartItem().put(1L, cartItem);

        // 2. Mock the database product to ensure it has enough stock for the update
        Product product = new Product();
        product.setId(1L);
        product.setAvailable(50);
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        // 3. Attempt to update the quantity to 10
        AddtoCartDTO dto = new AddtoCartDTO(1L, 10);
        cartService.updateCart(dto, cart);

        // 4. Verify the cart item quantity was updated
        assertEquals(10, cart.getCartItem().get(1L).getQuantity());
    }
}
