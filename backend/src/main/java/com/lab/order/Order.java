package com.lab.order;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "orders") // order 是 SQL 关键字，表名用 orders
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    public Long userId;
    public Long productId;
    public String productName; // 冗余快照：商品改名/改价不影响历史订单
    public Integer quantity;
    public BigDecimal amount;

    @Column(insertable = false, updatable = false)
    public LocalDateTime createdAt;
}
