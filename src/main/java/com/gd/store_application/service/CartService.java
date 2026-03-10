package com.gd.store_application.service;

import com.gd.store_application.dto.AddtoCartDTO;
import com.gd.store_application.dto.CartDTO;
import com.gd.store_application.model.Cart;

public interface CartService {
    void addToCart(AddtoCartDTO addtoCartDTO, Cart cart);

    CartDTO getCart(Cart cart);

    void removeFromCart(Long productId, Cart cart);

    void updateCart(AddtoCartDTO addtoCartDTO, Cart cart);
}
