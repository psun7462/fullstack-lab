package com.lab.product;

import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "products")
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    public String name;

    public BigDecimal price; // 金额用 BigDecimal / DECIMAL，绝不用 double

    public Integer stock;
}
