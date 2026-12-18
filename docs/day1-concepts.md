# Day 1 · 链路与核心概念

> 读法：先看「链路」建立全局感，再按需查「概念词典」。每个概念都标了**在本项目哪里**，对着代码看。

---

## 一、系统里的 7 条链路

### 链路 1：页面加载（浏览器 → 拿到页面）
```mermaid
sequenceDiagram
    participant B as 浏览器
    participant N as Nginx
    participant S as Spring Boot
    B->>N: GET http://localhost:8000/
    N-->>B: index.html
    B->>N: GET /assets/index-xxx.js（Vue 打包产物）
    N-->>B: JS 文件
    B->>B: 执行 JS，Vue 挂载到 #app，渲染页面
    B->>N: GET /api/products（onMounted 里发起）
    N->>S: 反向代理到 backend:8080
    S-->>B: JSON 商品列表 → Vue 渲染表格
```
要点：**页面和数据是分两次拿的**。先拿"空壳"（HTML/JS），再由 JS 调接口拿数据。这叫**前后端分离**。

### 链路 2：注册
`App.vue register()` → `api.js` POST `/api/auth/register` → `AuthController` 校验参数 → `UserService` 查重 → **BCrypt 哈希密码** → `UserRepository.save` → `INSERT INTO users`

### 链路 3：登录（签发 JWT）
`POST /api/auth/login` → `UserService.login` 按用户名查用户 → BCrypt 比对密码 → `JwtUtil.issue` **签发 token** → 返回前端 → 前端存进 `localStorage`

### 链路 4：带鉴权的业务请求（下单）—— 最重要
```
api.js 加请求头 Authorization: Bearer <token>
  → Nginx 转发
  → AuthInterceptor 验签 token，取出 userId        ← 鉴权
  → OrderController @Valid 校验参数                 ← 校验
  → OrderService @Transactional 开启事务            ← 业务 + 事务
      → SELECT 商品 → 判断库存 → UPDATE 库存 → INSERT 订单
  → COMMIT
  → 返回 {"code":0,"data":{...}}
```

### 链路 5：异常（出错时怎么回到页面）
`Service 抛 BizException("库存不足")` → `GlobalExceptionHandler` 捕获 → 转成 `{"code":2001,"msg":"库存不足"}` → `api.js` 发现 `code != 0` 抛错 → `App.vue` 的 `catch` → `notify()` 显示黄色提示

### 链路 6：启动（docker compose up）
```
mysql 启动 → 首次启动执行 init.sql 建表 → healthcheck 通过(healthy)
  → backend 启动，连上 mysql:3306，Tomcat 监听 8080
  → frontend(Nginx) 启动，监听 80，映射到宿主机 8000
```
`depends_on + condition: service_healthy` 保证顺序：数据库没就绪，后端不启动。

### 链路 7：构建（代码 → 镜像）
```
backend:  pom.xml + src  →[maven 镜像里编译]→ app.jar  →[拷进 JRE 镜像]→ 后端镜像
frontend: .vue + .js     →[node 镜像里 vite build]→ dist/ →[拷进 nginx 镜像]→ 前端镜像
```
这叫**多阶段构建**：编译工具不进最终镜像，镜像小、更安全。

---

## 二、概念词典

### 🌐 网络与协议

| 概念 | 一句话 | 本项目 |
|---|---|---|
| **HTTP** | 浏览器和服务器之间"一问一答"的文本协议：请求 = 方法 + URL + 头 + 体；响应 = 状态码 + 头 + 体 | 所有 `/api/*` |
| **HTTP 方法** | GET 查、POST 新建、PUT 改、DELETE 删 | `GET /api/products`、`POST /api/orders` |
| **状态码** | 200 成功、400 参数错、401 未登录、403 无权限、404 不存在、500 服务器错 | 不带 token 返回 401 |
| **REST** | 用"URL 表示资源 + HTTP 方法表示动作"的接口风格 | `/api/orders` 是资源，GET/POST 是动作 |
| **JSON** | 前后端交换数据的格式 `{"key":"value"}` | 所有请求体/响应体 |
| **端口** | 一台机器上区分不同程序的编号 | 8000 Nginx、8080 后端、3306 MySQL |
| **DNS** | 把名字解析成 IP | Docker 内置 DNS 把 `backend`、`mysql` 解析为容器 IP |
| **反向代理** | 客户端只认识代理，代理决定转给哪个后端服务 | `nginx.conf` 中 `/api/ → backend:8080` |
| **同源 / CORS** | 浏览器安全策略：协议+域名+端口都相同才算同源；不同源的请求需要服务端用 CORS 头允许 | 走 Nginx 代理后前后端同源（都是 :8000），所以不触发跨域 |

> 💡 **正向代理 vs 反向代理**：正向代理替**客户端**出门（VPN、翻墙）；反向代理替**服务端**接客（Nginx）。

### 🎨 前端

| 概念 | 一句话 | 本项目 |
|---|---|---|
| **SPA 单页应用** | 只有一个 HTML，页面切换由 JS 完成，不整页刷新 | `index.html` + `App.vue` |
| **Vue 响应式** | 数据变 → 页面自动变，不用手动操作 DOM | `ref()`：`products.value = ...` 后表格自动更新 |
| **组件** | 页面拆成可复用的块，`.vue` 文件 = 模板 + 逻辑 + 样式 | `App.vue` |
| **生命周期钩子** | 组件在特定时刻自动执行的函数 | `onMounted(loadAll)` 页面挂载后拉数据 |
| **Vite** | 前端构建工具：开发时热更新，上线时打包压缩 | `vite.config.js`、`npm run build` |
| **打包（build）** | 把 .vue/.ts 等浏览器不认识的东西编译成纯 HTML/JS/CSS | 产物在 `dist/` |
| **fetch** | 浏览器内置的发 HTTP 请求 API（axios 是它的封装） | `api.js` |
| **localStorage** | 浏览器本地键值存储，关了页面也还在 | 存 JWT |

### ⚙️ 后端

| 概念 | 一句话 | 本项目 |
|---|---|---|
| **Spring Boot** | Java 后端框架，内置 Tomcat 服务器，约定大于配置 | `LabApplication.java` |
| **注解** | `@Xxx` 标签，告诉框架"这个类/方法要怎么处理" | `@RestController`、`@Service`、`@Transactional` |
| **IoC / 依赖注入 (DI)** | 对象不自己 `new`，由框架创建并"注入"进来，便于解耦和测试 | `OrderService` 构造函数参数里的 Repository 由 Spring 传入 |
| **Bean** | 被 Spring 管理的对象 | 带 `@Service`/`@Component` 的类 |
| **分层架构** | Controller（HTTP）→ Service（业务）→ Repository（数据）各司其职 | 见 day1-architecture.md 第 3 节 |
| **拦截器 Interceptor** | 请求到达 Controller 之前/之后统一处理的钩子 | `AuthInterceptor` 统一鉴权 |
| **参数校验** | 用注解声明规则，框架自动校验 | `@NotBlank @Size(min=3)` |
| **统一响应** | 所有接口返回同一种结构，前端处理简单 | `Result{code,msg,data}` |
| **全局异常处理** | 任何地方抛异常，都在一个地方统一转成 JSON | `GlobalExceptionHandler` |
| **配置外置** | 配置不写死在代码里，用环境变量覆盖 | `application.yml` 中 `${DB_HOST:localhost}` |

### 🔐 认证与安全（含 JWT）

#### JWT（JSON Web Token）是什么
一个**服务器签过名的"通行证"字符串**，格式是 `头.载荷.签名`，三段用 `.` 分隔，每段是 Base64 编码：

```
eyJhbGciOiJIUzI1NiJ9 . eyJzdWIiOiIxIiwidXNlcm5hbWUiOiJhbGljZSIsImV4cCI6...} . kX9f3...
      Header                          Payload                                 Signature
```

| 部分 | 解码后 | 作用 |
|---|---|---|
| Header | `{"alg":"HS256"}` | 用什么算法签名 |
| Payload | `{"sub":"1","username":"alice","iat":...,"exp":...}` | 携带的信息：用户 id、签发时间、过期时间 |
| Signature | `HMAC-SHA256(header.payload, 服务器密钥)` | **防篡改**：改了 payload，签名就对不上 |

#### JWT 工作流程
```mermaid
sequenceDiagram
    participant F as 前端
    participant S as 后端
    F->>S: 登录 用户名+密码
    S->>S: 校验密码 ✔，用密钥签发 JWT
    S-->>F: token
    F->>F: 存 localStorage
    F->>S: 之后每次请求带 Authorization: Bearer token
    S->>S: 用同一个密钥验签 + 检查过期 → 得到 userId
    Note over S: 不查数据库、不存 session
```

#### 三个关键认知
1. **JWT 是签名，不是加密**。任何人都能解码看到 payload（去 jwt.io 试试）→ **绝不能放密码等敏感信息**。签名只保证"没被改过、确实是我发的"。
2. **无状态**：服务器不存登录状态，只要有密钥就能验证。所以后端可以开 10 个实例，请求打到哪个都行 → **这是水平扩容和微服务的基础**。
3. **缺点**：签发后在过期前一直有效，服务器很难"踢人下线"。常见补救：短有效期 access token + refresh token，或 Redis 黑名单（Day 2 之后可以做）。

#### JWT vs Session

| | Session | JWT |
|---|---|---|
| 登录状态存哪 | **服务器**内存/Redis，浏览器只存一个 sessionId（Cookie） | **客户端**，服务器不存 |
| 多台服务器 | 需要共享 session（如放 Redis） | 天然支持，共享密钥即可 |
| 踢人下线 | 删掉 session 即可 | 难，需要黑名单 |
| 适合 | 传统单体网站 | 前后端分离、移动端、微服务 |

#### 其他安全概念

| 概念 | 一句话 | 本项目 |
|---|---|---|
| **认证 vs 授权** | 认证 = 你是谁（登录）；授权 = 你能干什么（权限） | 目前只做了认证 |
| **Bearer** | "持有者"：谁拿着 token 谁就是这个用户 → token 泄露 = 账号被盗，所以生产必须 HTTPS | `Authorization: Bearer xxx` |
| **哈希 vs 加密** | 加密可解密还原；哈希单向不可逆 | 密码用哈希 |
| **BCrypt** | 专为密码设计的慢哈希，自带随机"盐"，同一密码每次结果不同，抗彩虹表和暴力破解 | `UserService` 中 `encoder.encode()` |

### 🗄️ 数据库

| 概念 | 一句话 | 本项目 |
|---|---|---|
| **关系型数据库** | 数据存在表里，表之间通过 id 关联，用 SQL 操作 | MySQL |
| **主键** | 每行的唯一标识 | `id BIGINT AUTO_INCREMENT` |
| **索引** | 像书的目录，让查询从"全表扫描"变成"直接定位"；代价是写入变慢、占空间 | `idx_user_id` 加速"我的订单" |
| **唯一索引** | 索引 + 约束不能重复 | `uk_username` 防重复注册 |
| **事务** | 一组操作要么全成功、要么全回滚 | `@Transactional` 扣库存 + 写订单 |
| **ACID** | 原子性、一致性、隔离性、持久性 —— 事务的四个保证 | — |
| **JDBC** | Java 连数据库的标准接口 | `mysql-connector-j` 驱动 |
| **连接池** | 预先建好一批数据库连接复用，避免每次请求都新建（很慢） | Spring Boot 默认 HikariCP，Day 3 压测时会调它 |
| **ORM / JPA** | 对象关系映射：操作 Java 对象，框架自动生成 SQL | `@Entity`、`JpaRepository`；国内另一主流是 MyBatis（手写 SQL） |
| **DECIMAL** | 精确小数，金额专用；`double` 有精度误差（0.1+0.2≠0.3） | `price DECIMAL(10,2)` |
| **冗余字段 / 快照** | 故意重复存一份数据，换取历史不变或查询更快 | 订单里存 `product_name` |

### 🐳 容器与部署

| 概念 | 一句话 | 本项目 |
|---|---|---|
| **镜像 Image** | 程序 + 运行环境打成的只读包（类比：安装包 / 类） | `fullstack-lab-backend` |
| **容器 Container** | 镜像跑起来的实例（类比：进程 / 对象） | `fullstack-lab-backend-1` |
| **Dockerfile** | 描述如何构建镜像的脚本 | `backend/Dockerfile` |
| **多阶段构建** | 用一个镜像编译，再把产物拷到另一个干净镜像 | 两个 Dockerfile 都是 |
| **数据卷 Volume** | 容器删了数据还在的持久化存储 | `mysql-data` |
| **端口映射** | 宿主机端口 → 容器端口 | `"8000:80"` |
| **Docker 网络** | 同一 compose 里的容器在一个虚拟网络，用服务名互访 | `backend` 连 `mysql:3306` |
| **docker-compose** | 用一个 YAML 描述多个容器及其关系，一键启停 | `docker-compose.yml` |
| **健康检查** | 定期探测服务是否真的可用（不只是进程在） | mysql 的 `healthcheck` |

---

## 三、自测：能用自己的话说清楚就过关

1. 从输入网址到看到商品列表，经过了哪几跳？各是什么协议、什么端口？
2. JWT 三段分别是什么？为什么能防篡改却不能防偷看？
3. 为什么说 JWT 让后端"无状态"？这对开 10 台后端服务器意味着什么？
4. 为什么数据库存密码哈希而不是密码？BCrypt 的"盐"解决什么问题？
5. 一个请求进来，Interceptor、Controller、Service、Repository 的执行顺序和职责？
6. `@Transactional` 解决了什么问题？没解决什么问题？（提示：并发）
7. 镜像和容器的关系？`docker compose down -v` 的 `-v` 删了什么？
