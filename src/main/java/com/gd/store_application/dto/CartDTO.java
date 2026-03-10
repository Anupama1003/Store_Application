package com.gd.store_application.dto;

import java.math.BigDecimal;
import java.util.List;

public record CartDTO(List<CartItemDTO> items, BigDecimal subTotal) {}
