package com.gd.store_application.model;

import java.util.HashMap;
import java.util.Map;
import lombok.Data;

@Data
public class Cart {
    Map<Long, CartItem> cartItem = new HashMap<>();
}
