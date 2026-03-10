package com.gd.store_application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.gd.store_application.dto.OrderDTO;
import com.gd.store_application.exceptions.InsufficientStockException;
import com.gd.store_application.model.Cart;
import com.gd.store_application.model.CartItem;
import com.gd.store_application.model.Order;
import com.gd.store_application.model.Product;
import com.gd.store_application.model.User;
import com.gd.store_application.repository.OrderRepository;
import com.gd.store_application.repository.ProductRepository;
import com.gd.store_application.repository.UserRepository;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

@ExtendWith(MockitoExtension.class)
class OrderServiceImplTest {

    @Mock private OrderRepository orderRepository;

    @Mock private ProductRepository productRepository;

    @Mock private UserRepository userRepository;

    // REMOVED: @Mock private HttpSession session;

    @Mock private SecurityContext securityContext;

    @Mock private Authentication authentication;

    @InjectMocks private OrderServiceImpl orderService;

    private static final String TEST_EMAIL = "test@example.com";

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    private void setupAuthenticatedUser() {
        SecurityContextHolder.setContext(securityContext);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getPrincipal()).thenReturn(TEST_EMAIL);
    }

    @Test
    void testCheckout_Success() {
        setupAuthenticatedUser();

        User user = new User();
        user.setId(1L);
        user.setEmail(TEST_EMAIL);
        when(userRepository.findByEmail(TEST_EMAIL)).thenReturn(Optional.of(user));

        // Create the Cart object directly instead of mocking the session
        Cart cart = new Cart();
        CartItem cartItem = new CartItem(1L, "Product", 2, new BigDecimal("10.00"));
        cart.getCartItem().put(1L, cartItem);

        Product product = new Product();
        product.setId(1L);
        product.setPrice(new BigDecimal("10.00"));
        product.setAvailable(10);
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        Order savedOrder = new Order();
        savedOrder.setId(100L);
        savedOrder.setStatus("PLACED");
        when(orderRepository.save(any(Order.class))).thenReturn(savedOrder);

        // Execute by passing the 'cart' object directly
        OrderDTO orderDTO = orderService.checkout(cart);

        // Verify
        assertEquals(100L, orderDTO.orderId());
        assertEquals("PLACED", orderDTO.status());
        verify(productRepository, times(1)).save(any(Product.class));

        // REMOVED: verify(session, times(1)).removeAttribute(CART_SESSION_KEY);
    }

    @Test
    void testCheckout_EmptyCart() {
        setupAuthenticatedUser();

        when(userRepository.findByEmail(TEST_EMAIL)).thenReturn(Optional.of(new User()));

        // Create an empty cart directly
        Cart emptyCart = new Cart();

        assertThrows(IllegalStateException.class, () -> orderService.checkout(emptyCart));
    }

    @Test
    void testCheckout_InsufficientStock() {
        setupAuthenticatedUser();

        when(userRepository.findByEmail(TEST_EMAIL)).thenReturn(Optional.of(new User()));

        // Create a cart with items directly
        Cart cart = new Cart();
        cart.getCartItem().put(1L, new CartItem(1L, "Product", 10, new BigDecimal("10.00")));

        Product product = new Product();
        product.setId(1L);
        product.setAvailable(5); // Only 5 available, but 10 requested
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        assertThrows(InsufficientStockException.class, () -> orderService.checkout(cart));
    }

    @Test
    void testCheckout_UserNotAuthenticated() {
        SecurityContextHolder.setContext(securityContext);
        when(securityContext.getAuthentication()).thenReturn(null);

        // We just need a dummy cart to pass to the method
        Cart dummyCart = new Cart();

        IllegalStateException exception =
                assertThrows(IllegalStateException.class, () -> orderService.checkout(dummyCart));
        assertEquals("User is not authenticated.", exception.getMessage());
    }
}
