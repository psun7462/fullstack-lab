# Day 1 · 单体全栈架构

## 1. 整体架构

```mermaid
flowchart LR
    B["浏览器<br/>Vue 页面"] -->|"HTTP :8000"| N["Nginx 容器 frontend<br/>静态文件 + 反向代理"]
    N -->|"/ → html/js/css"| B
    N -->|"/api/* → backend:8080"| S["Spring Boot 容器 backend"]
    S -->|"JDBC :3306"| M[("MySQL 容器 mysql")]
```

三个容器由 `docker-compose.yml` 编排，在同一个 Docker 网络里，**用服务名互相访问**（`backend`、`mysql`）。

## 2. 一个请求的完整旅程：点击"购买"

```mermaid
sequenceDiagram
    participant V as Vue (App.vue)
    participant A as api.js
    participant N as Nginx
    participant I as AuthInterceptor
    participant C as OrderController
    participant S as OrderService
    participant R as Repository/JPA
    participant D as MySQL

    V->>A: buy(p) → api.createOrder(id, 1)
    A->>N: POST /api/orders<br/>Authorization: Bearer JWT<br/>{"productId":1,"quantity":1}
    N->>I: proxy_pass http://backend:8080
    I->>I: 验签 JWT → userId
    I->>C: request.userId = 7
    C->>C: @Valid 校验参数
    C->>S: create(userId, productId, qty)
    S->>D: BEGIN（@Transactional）
    S->>R: findById(productId)
    R->>D: SELECT * FROM products WHERE id=?
    S->>S: 库存够吗？stock - qty
    R->>D: UPDATE products SET stock=? WHERE id=?
    R->>D: INSERT INTO orders ...
    S->>D: COMMIT
    C-->>A: 200 {"code":0,"data":{订单}}
    A-->>V: 刷新页面数据 → 库存变化
```

## 3. 后端分层（记住这一张就够）

| 层 | 文件 | 职责 | 不该做什么 |
|---|---|---|---|
| Interceptor | `auth/AuthInterceptor` | 统一鉴权 | 写业务 |
| Controller | `*Controller` | URL 映射、参数校验、返回 JSON | 写业务逻辑、写 SQL |
| Service | `*Service` | 业务规则、事务 | 关心 HTTP |
| Repository | `*Repository` | 读写数据库 | 写业务判断 |
| Entity | `User/Product/Order` | Java 对象 ↔ 表的行 | — |

## 4. 动手验证（每条都做一遍）

1. **跟踪请求**：浏览器 F12 → Network，点"购买"，看请求头里的 `Authorization`、请求体、响应体。
2. **看 SQL**：`docker compose logs -f backend`，点一次购买，数出执行了几条 SQL。
3. **看数据库**：`docker compose exec mysql mysql -ulab -plab123 lab -e "select * from orders"`
4. **解码 JWT**：把 localStorage 里的 token 贴到 https://jwt.io ，看 payload 里有什么。为什么不能放密码？
5. **绕过前端**：前端只是"一个客户端"，用 curl 直接调后端：
   ```powershell
   curl.exe -s localhost:8080/api/products
   curl.exe -s -X POST localhost:8080/api/orders -H "Content-Type: application/json" -d "{\"productId\":1,\"quantity\":1}"   # 401，没带 token
   ```
6. **搞破坏**：`docker compose stop mysql`，刷新页面会发生什么？再 `start` 回来。

## 5. 必须能回答的问题

- 为什么浏览器访问 `:8000`，却能调到 `:8080` 的后端？（反向代理 / 同源）
- JWT 和 Session 的区别？为什么说 JWT 让后端"无状态"，这对扩容有什么好处？
- `@Transactional` 去掉会怎样？（扣了库存但订单没写成功）
- `OrderService.create` 里"先查再改"有什么并发问题？（→ Day 3）
- 删掉 `mysql-data` 卷（`docker compose down -v`）会发生什么？
