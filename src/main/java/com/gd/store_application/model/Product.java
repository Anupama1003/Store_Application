package com.gd.store_application.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Entity
@Table(name = "product")
@NoArgsConstructor
@AllArgsConstructor
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private int available;

    @Column(nullable = false)
    private BigDecimal price;

    public Product(String title, int available, BigDecimal price) {
        this.title = title;
        this.available = available;
        this.price = price;
    }
}
