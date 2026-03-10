package com.gd.store_application.model;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CartItem {

    private Long id;

    private String productTitle;

    private int quantity;

    private BigDecimal pricePerUnit;
}
