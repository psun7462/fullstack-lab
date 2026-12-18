-- MySQL 容器首次启动时自动执行（数据卷为空时才执行）
SET NAMES utf8mb4;

CREATE TABLE IF NOT EXISTS users (
    id            BIGINT PRIMARY KEY AUTO_INCREMENT,
    username      VARCHAR(32)  NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_username (username)          -- 唯一索引：登录按用户名查，且防重复注册
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS products (
    id    BIGINT PRIMARY KEY AUTO_INCREMENT,
    name  VARCHAR(100)  NOT NULL,
    price DECIMAL(10,2) NOT NULL,
    stock INT           NOT NULL DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS orders (
    id           BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id      BIGINT        NOT NULL,
    product_id   BIGINT        NOT NULL,
    product_name VARCHAR(100)  NOT NULL,
    quantity     INT           NOT NULL,
    amount       DECIMAL(10,2) NOT NULL,
    created_at   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    KEY idx_user_id (user_id)                  -- 普通索引："我的订单" 按 user_id 查
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO products (name, price, stock) VALUES
    ('机械键盘', 299.00, 100),
    ('无线鼠标', 99.00, 200),
    ('27寸显示器', 1299.00, 50),
    ('秒杀商品：限量耳机', 1.00, 10);
