package com.gd.store_application.dto;

import java.math.BigDecimal;

public record ProductDTO(Long id, String title, int available, BigDecimal price) {}
