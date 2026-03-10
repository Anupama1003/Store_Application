package com.gd.store_application.dto;

import java.math.BigDecimal;

public record CartItemDTO(
        int ordinal, Long productId, String productTitle, int quantity, BigDecimal pricePerUnit) {}
