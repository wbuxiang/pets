# PetBoard 后端项目开发规范指南

为保证代码质量、可维护性、安全性与可扩展性，请在开发过程中严格遵循以下规范。

## 一、项目基本信息

- **项目名称**：PetBoard-backend
- **作者**：30837
- **用户工作目录**：`E:\Design\PetBoard-backend`
- **开发环境**：Windows 11
- **构建工具**：Gradle (Groovy DSL)

## 二、技术栈与 SDK 版本

- **主框架**：Spring Boot 3.5.13
- **语言版本**：Java 17 (Toolchain)
- **核心依赖**：
    - `spring-boot-starter-web` (Web 模块)
    - `spring-boot-starter-security` (安全认证)
    - `spring-boot-starter-validation` (参数校验)
    - `mybatis-plus-spring-boot3-starter:3.5.11` (ORM 框架)
    - `druid-spring-boot-starter:1.2.24` (数据库连接池)
    - `spring-boot-starter-data-redis` (缓存)
    - `jjwt:0.11.5` (JWT 令牌)
    - `springdoc-openapi-starter-webmvc-ui:2.8.8` (API 文档)

## 三、项目目录结构

本项目采用标准的 Gradle + Spring Boot 多模块/单体混合结构，后端核心代码位于 `src` 目录下。

```text
PetBoard-backend
├── src
│   ├── main
│   │   ├── java
│   │   │   └── com
│   │   │       └── qijun
│   │   │           └── petboard
│   │   │               └── petsystem          # 核心业务包
│   │   │                   ├── common         # 公共模块 (常量、枚举、结果集)
│   │   │                   ├── config         # 配置类 (Security, Swagger, Redis, MyBatis等)
│   │   │                   ├── controller     # 控制层
│   │   │                   ├── dto            # 数据传输对象
│   │   │                   ├── entity         # 数据库实体
│   │   │                   ├── handler        # MyBatis Plus 类型处理器等
│   │   │                   ├── mapper         # 持久层
│   │   │                   ├── service        # 业务逻辑层
│   │   │                   │   └── impl       # 业务逻辑实现类
│   │   │                   ├── task           # 定时任务
│   │   │                   ├── util           # 工具类
│   │   │                   └── vo             # 视图对象
│   │   └── resources
│   │       ├── mybatis        # MyBatis XML 映射文件存放目录
│   │       ├── sql            # 数据库脚本
│   │       ├── static         # 静态资源
│   │       └── templates      # 模板文件
│   └── test
│       └── java               # 单元测试目录
├── logs                        # 日志输出目录
├── petboard-admin             # 前端管理端项目
└── petboard-mobile            # 前端移动端项目
```

## 四、分层架构规范

| 层级             | 职责说明                    | 开发约束与注意事项                                                      |
|----------------|-------------------------|----------------------------------------------------------------|
| **Controller** | 处理 HTTP 请求与响应，定义 API 接口 | 不得直接访问数据库，必须通过 Service 层调用；使用 Swagger 注解生成文档                   |
| **Service**    | 实现业务逻辑、事务管理与数据校验        | 必须通过 Mapper 层访问数据库；返回 DTO/VO 而非 Entity（除非必要）                   |
| **Mapper**     | 数据库访问与持久化操作             | 继承 `BaseMapper` (MyBatis Plus)；复杂 SQL 放在 `resources/mybatis` 下 |
| **Entity**     | 映射数据库表结构                | 不得直接返回给前端（需转换为 DTO/VO）；包名统一为 `entity`                          |

### 接口与实现分离

- 所有 Service 接口实现类需放在 `service.impl` 子包中。

## 五、通用开发规则 (基于依赖总结)

### 1. 数据库操作 (MyBatis Plus)

- 优先使用 MyBatis Plus 提供的内置 CRUD 方法 (`save`, `updateById`, `list`, `page` 等)。
- 使用 `Wrapper` 构造复杂查询条件，禁止手动拼接 SQL 字符串。
- 分页查询需配置分页插件，使用 `IPage` 接口。
- 复杂的多表关联查询建议编写 XML 映射文件，存放在 `resources/mybatis` 目录下。

### 2. 安全规范

- **认证授权**：基于 Spring Security + JWT。
    - Token 生成与解析需统一封装在工具类或 Service 中。
    - 敏感接口需配置相应的权限注解。
- **输入校验**：
    - 使用 `@Valid` 与 JSR-303 校验注解（如 `@NotBlank`, `@Size` 等）。
    - 注意：Spring Boot 3.x 中校验注解位于 `jakarta.validation.constraints.*`。

### 3. 缓存策略

- 合理使用 Redis 缓存热点数据，减少数据库压力。
- 缓存 Key 的命名应遵循规范，如 `module:business:id` (例: `user:profile:1001`)。

### 4. 文件上传

- 文件存储使用七牛云 OSS，相关配置应统一管理。
- 上传前需校验文件类型、大小，防止安全漏洞。

### 5. 异步与通知

- 使用 WebSocket 处理实时消息推送。
- 使用 Java Mail Sender 处理邮件验证码发送，注意异步处理防止阻塞主线程。

## 六、代码风格规范

### 命名规范

| 类型    | 命名方式             | 示例                   |
|-------|------------------|----------------------|
| 类名    | UpperCamelCase   | `UserServiceImpl`    |
| 方法/变量 | lowerCamelCase   | `saveUser()`         |
| 常量    | UPPER_SNAKE_CASE | `MAX_LOGIN_ATTEMPTS` |

### 注释规范

- **语言要求**：使用中文（用户的第一语言）进行注释说明。
- 所有类、方法、字段需添加 **Javadoc** 注释。
- 复杂业务逻辑必须添加行内注释解释逻辑。

### 类型命名规范（阿里巴巴风格）

| 后缀     | 用途说明     | 示例          |
|--------|----------|-------------|
| DTO    | 数据传输对象   | `UserDTO`   |
| Entity | 数据库实体对象  | `User`      |
| VO     | 视图展示对象   | `UserVO`    |
| Query  | 查询参数封装对象 | `UserQuery` |

### 实体类简化工具

- 使用 Lombok 注解替代手动编写 getter/setter/构造方法：
    - `@Data`
    - `@NoArgsConstructor`
    - `@AllArgsConstructor`
    - `@Slf4j` (日志)

## 七、扩展性与日志规范

### 日志记录

- 统一使用 `@Slf4j` 注解记录日志。
- 禁止在代码中使用 `System.out.println`。
- 日志级别使用规范：
    - `ERROR`: 系统错误、异常堆栈。
    - `WARN`: 警告信息（如参数校验失败）。
    - `INFO`: 关键业务流程（如用户登录、订单创建）。
    - `DEBUG`: 调试信息（生产环境需关闭）。

## 八、编码原则总结

| 原则        | 说明                      |
|-----------|-------------------------|
| **SOLID** | 高内聚、低耦合，增强可维护性与可扩展性     |
| **DRY**   | 避免重复代码，提高复用性            |
| **KISS**  | 保持代码简洁易懂                |
| **YAGNI** | 不实现当前不需要的功能             |
| **OWASP** | 防范常见安全漏洞，如 SQL 注入、XSS 等 |
