package com.lab.user;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import java.time.LocalDateTime;

/** Entity：一个类 ↔ 一张表，一个对象 ↔ 一行。为简洁使用 public 字段。 */
@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    public String username;

    @JsonIgnore // 永远不要把密码哈希返回给前端
    public String passwordHash;

    @Column(insertable = false, updatable = false)
    public LocalDateTime createdAt;
}
