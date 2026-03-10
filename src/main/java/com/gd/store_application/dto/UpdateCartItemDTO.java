package com.gd.store_application.dto;

import jakarta.validation.constraints.Min;

public record UpdateCartItemDTO(@Min(1) int quantity) {}
