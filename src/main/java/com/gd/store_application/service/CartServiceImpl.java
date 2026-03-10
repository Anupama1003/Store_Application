package com.gd.store_application.service;

import com.gd.store_application.dto.AddtoCartDTO;
import com.gd.store_application.dto.CartDTO;
import com.gd.store_application.dto.CartItemDTO;
import com.gd.store_application.exceptions.InsufficientStockException;
import com.gd.store_application.exceptions.ResourceNotFoundException;
import com.gd.store_application.model.Cart;
import com.gd.store_application.model.CartItem;
import com.gd.store_application.model.Product;
import com.gd.store_application.repository.ProductRepository;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private final ProductRepository productRepository;

    @Override
    public void addToCart(AddtoCartDTO dto, Cart cart) {
        Product product =
                productRepository
                        .findById(dto.productId())
                        .orElseThrow(
                                () -> new ResourceNotFoundException("The product is not present"));

        if (product.getAvailable() < dto.quantity()) {
            throw new InsufficientStockException("Out of stock");
        }

        CartItem cartItem = cart.getCartItem().get(product.getId());
        if (cartItem != null) {
            cartItem.setQuantity(cartItem.getQuantity() + dto.quantity());
        } else {
            cartItem =
                    new CartItem(
                            product.getId(),
                            product.getTitle(),
                            dto.quantity(),
                            product.getPrice());
            cart.getCartItem().put(product.getId(), cartItem);
        }
    }

    @Override
    public CartDTO getCart(Cart cart) {
        List<CartItemDTO> itemDTOs = new ArrayList<>();
        AtomicInteger atomicInteger = new AtomicInteger(1);
        BigDecimal subTotal = BigDecimal.ZERO;

        for (CartItem item : cart.getCartItem().values()) {
            itemDTOs.add(
                    new CartItemDTO(
                            atomicInteger.getAndIncrement(),
                            item.getId(),
                            item.getProductTitle(),
                            item.getQuantity(),
                            item.getPricePerUnit()));
            subTotal =
                    subTotal.add(
                            item.getPricePerUnit()
                                    .multiply(BigDecimal.valueOf(item.getQuantity())));
        }
        return new CartDTO(itemDTOs, subTotal);
    }

    @Override
    public void removeFromCart(Long productId, Cart cart) {
        if (cart.getCartItem().remove(productId) == null) {
            throw new ResourceNotFoundException("Product not found in cart with id: " + productId);
        }
    }

    @Override
    public void updateCart(AddtoCartDTO addtoCartDTO, Cart cart) {
        Long productId = addtoCartDTO.productId();
        int newQuantity = addtoCartDTO.quantity();

        CartItem item = cart.getCartItem().get(productId);

        if (item == null) {
            throw new ResourceNotFoundException("Product not found in cart with id: " + productId);
        }

        Product product =
                productRepository
                        .findById(productId)
                        .orElseThrow(
                                () ->
                                        new ResourceNotFoundException(
                                                "Product not found in cart with id: " + productId));

        if (product.getAvailable() < newQuantity) {
            throw new InsufficientStockException(
                    "Not enough stock for product: " + product.getTitle());
        }
        item.setQuantity(newQuantity);
    }
}
