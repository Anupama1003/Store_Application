package com.gd.store_application.service;

import com.gd.store_application.dto.OrderDTO;
import com.gd.store_application.model.Cart;

public interface OrderService {
    OrderDTO checkout(Cart cart);
}
