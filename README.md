# 企业级在线图书管理系统

## 项目概述

本项目是一个功能完善的企业级在线图书管理平台，采用前后端分离架构，服务于图书馆管理员与普通读者。系统实现了图书的全生命周期管理，包括新书入库、信息修订、下架注销等核心 CRUD 操作，并具备精细化的用户认证与权限管控模块。

## 技术栈

| 技术 | 版本 | 说明 |
|------|------|------|
| Spring Boot | 2.7.18 | 核心框架 |
| JDK | 1.8 | Java 版本 |
| MyBatis-Plus | 3.5.5 | ORM 框架 |
| Spring Security | 5.7.x | 安全框架 |
| JJWT | 0.11.5 | JWT 工具 |
| H2 Database | 2.1.x | 嵌入式数据库 |
| Lombok | 1.18.30 | 代码简化工具 |
| JUnit 5 | 5.9.x | 测试框架 |
| Mockito | 4.x | Mock 框架 |
| Maven | 3.6+ | 构建工具 |

## 项目结构

```
book-manage/
├── src/
│   ├── main/
│   │   ├── java/com/example/bookmanage/
│   │   │   ├── common/              # 通用模块
│   │   │   │   ├── Result.java      # 统一响应封装
│   │   │   │   └── GlobalExceptionHandler.java  # 全局异常处理
│   │   │   ├── config/              # 配置类
│   │   │   │   ├── SecurityConfig.java       # Spring Security 配置
│   │   │   │   └── MyBatisPlusConfig.java    # MyBatis-Plus 配置
│   │   │   ├── controller/          # 控制层
│   │   │   │   ├── AuthController.java       # 认证接口
│   │   │   │   ├── BookController.java       # 图书管理接口
│   │   │   │   ├── BorrowController.java     # 借阅管理接口
│   │   │   │   └── UserController.java       # 用户管理接口
│   │   │   ├── dto/                 # 数据传输对象
│   │   │   │   ├── LoginDTO.java
│   │   │   │   ├── RegisterDTO.java
│   │   │   │   └── BookSearchDTO.java
│   │   │   ├── entity/              # 实体类
│   │   │   │   ├── User.java
│   │   │   │   ├── Book.java
│   │   │   │   ├── BorrowRecord.java
│   │   │   │   └── Role.java
│   │   │   ├── mapper/              # Mapper 接口
│   │   │   │   ├── UserMapper.java
│   │   │   │   ├── BookMapper.java
│   │   │   │   └── BorrowRecordMapper.java
│   │   │   ├── security/            # 安全模块
│   │   │   │   ├── JwtTokenUtil.java         # JWT 工具类
│   │   │   │   └── JwtAuthenticationFilter.java  # JWT 认证过滤器
│   │   │   ├── service/             # 业务逻辑层
│   │   │   │   ├── UserService.java
│   │   │   │   ├── BookService.java
│   │   │   │   └── BorrowService.java
│   │   │   └── BookManageApplication.java   # 启动类
│   │   └── resources/
│   │       ├── application.yml      # 应用配置
│   │       ├── db/                  # 数据库脚本
│   │       │   ├── schema.sql       # 表结构
│   │       │   └── data.sql         # 初始化数据
│   │       └── mapper/              # MyBatis XML 映射
│   │           ├── BookMapper.xml
│   │           └── BorrowRecordMapper.xml
│   └── test/                        # 测试代码
├── data/                            # H2 数据库文件（运行时生成）
└── pom.xml
```

## 核心功能

### 1. 用户认证与授权
- 用户登录/注册
- JWT 令牌认证
- 基于角色的访问控制（RBAC）
- 角色区分：ADMIN（管理员）、READER（普通读者）

### 2. 图书管理
- 图书 CRUD 操作（新增、查询、更新、删除）
- 多维度模糊检索（书名、作者、ISBN、出版社）
- 分类管理
- 库存管理

### 3. 借阅管理
- 图书借阅
- 图书归还
- 续借功能
- 借阅记录查询
- 逾期提醒
- 借阅统计

### 4. 用户管理（管理员功能）
- 用户列表查询
- 用户状态管理
- 创建管理员账号

## 数据库设计

### 系统用户表 (sys_user)
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键 |
| username | VARCHAR(50) | 用户名 |
| password | VARCHAR(255) | 密码（BCrypt加密） |
| nickname | VARCHAR(100) | 昵称 |
| email | VARCHAR(100) | 邮箱 |
| phone | VARCHAR(20) | 手机号 |
| role | VARCHAR(20) | 角色：ADMIN/READER |
| status | INT | 状态：1-启用，0-禁用 |
| create_time | TIMESTAMP | 创建时间 |
| update_time | TIMESTAMP | 更新时间 |
| deleted | INT | 逻辑删除标记 |

### 图书表 (book)
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键 |
| isbn | VARCHAR(20) | ISBN 编号 |
| title | VARCHAR(255) | 书名 |
| author | VARCHAR(100) | 作者 |
| publisher | VARCHAR(100) | 出版社 |
| publish_date | VARCHAR(20) | 出版日期 |
| category | VARCHAR(50) | 分类 |
| pages | INT | 页数 |
| price | DECIMAL(10,2) | 价格 |
| stock | INT | 总库存 |
| available_stock | INT | 可借库存 |
| description | TEXT | 简介 |
| location | VARCHAR(100) | 馆藏位置 |

### 借阅记录表 (borrow_record)
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键 |
| user_id | BIGINT | 用户ID |
| book_id | BIGINT | 图书ID |
| borrow_time | TIMESTAMP | 借阅时间 |
| due_time | TIMESTAMP | 应还时间 |
| return_time | TIMESTAMP | 实际归还时间 |
| status | INT | 状态：0-借阅中，1-已归还 |

## 核心代码解析

### 1. 统一响应封装 - [Result.java](file:///d:/my_project/trae-solo/book-manage/src/main/java/com/example/bookmanage/common/Result.java)

```java
@Data
public class Result<T> {
    private Integer code;
    private String message;
    private T data;
    
    public static <T> Result<T> success(T data) { ... }
    public static <T> Result<T> error(String message) { ... }
}
```
统一所有 API 接口的返回格式，便于前端统一处理。

### 2. JWT 工具类 - [JwtTokenUtil.java](file:///d:/my_project/trae-solo/book-manage/src/main/java/com/example/bookmanage/security/JwtTokenUtil.java)

核心功能：
- `generateToken()` - 生成 JWT 令牌
- `validateToken()` - 验证令牌有效性
- `getUsernameFromToken()` - 从令牌中提取用户名
- 使用 HS512 签名算法，令牌有效期 24 小时

### 3. JWT 认证过滤器 - [JwtAuthenticationFilter.java](file:///d:/my_project/trae-solo/book-manage/src/main/java/com/example/bookmanage/security/JwtAuthenticationFilter.java)

- 继承 `OncePerRequestFilter`，确保每个请求只执行一次
- 从请求头 `Authorization: Bearer <token>` 中提取 JWT
- 验证令牌并设置 Spring Security 上下文

### 4. 安全配置 - [SecurityConfig.java](file:///d:/my_project/trae-solo/book-manage/src/main/java/com/example/bookmanage/config/SecurityConfig.java)

```java
@Configuration
@EnableWebSecurity
@EnableGlobalMethodSecurity(prePostEnabled = true)
public class SecurityConfig {
    // 配置 BCrypt 密码编码器
    // 配置无状态 Session 策略
    // 配置权限规则：
    //   - /auth/**、/h2-console/** 公开访问
    //   - GET /books/** 公开访问
    //   - 其他接口需要认证
    // 配置 CORS 跨域支持
}
```

### 5. 图书服务 - [BookService.java](file:///d:/my_project/trae-solo/book-manage/src/main/java/com/example/bookmanage/service/BookService.java)

核心方法：
- `searchBooks()` - 多条件模糊查询，支持分页
- `addBook()` - 新增图书
- `updateBook()` - 更新图书信息，自动计算库存变化
- `decreaseAvailableStock()` / `increaseAvailableStock()` - 库存管理
- `getAllCategories()` - 获取所有分类（使用 Java 8 Stream API 去重排序）

### 6. 借阅服务 - [BorrowService.java](file:///d:/my_project/trae-solo/book-manage/src/main/java/com/example/bookmanage/service/BorrowService.java)

核心功能：
- `borrowBook()` - 借阅图书，带有事务支持
- `returnBook()` - 归还图书
- `renewBook()` - 续借（延期 30 天）
- `getBorrowStatistics()` - 借阅统计，使用 Stream API 进行数据聚合

### 7. 全局异常处理 - [GlobalExceptionHandler.java](file:///d:/my_project/trae-solo/book-manage/src/main/java/com/example/bookmanage/common/GlobalExceptionHandler.java)

统一处理各类异常：
- 运行时异常
- 认证异常
- 参数校验异常
- 系统异常

## API 接口文档

### 认证接口

| 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|
| POST | /api/auth/login | 用户登录 | 公开 |
| POST | /api/auth/register | 用户注册 | 公开 |
| GET | /api/auth/me | 获取当前用户信息 | 已认证 |

**登录示例：**
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"123456"}'
```

响应：
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "token": "eyJhbGciOiJIUzUxMiJ9...",
    "user": {
      "id": 1,
      "username": "admin",
      "nickname": "系统管理员",
      "role": "ADMIN"
    }
  }
}
```

### 图书接口

| 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|
| GET | /api/books/search | 图书检索 | 公开 |
| GET | /api/books/{id} | 获取图书详情 | 公开 |
| GET | /api/books/categories | 获取分类列表 | 公开 |
| GET | /api/books | 获取全部图书（分页） | ADMIN |
| POST | /api/books | 新增图书 | ADMIN |
| PUT | /api/books | 更新图书 | ADMIN |
| DELETE | /api/books/{id} | 删除图书 | ADMIN |

**图书检索示例：**
```bash
curl "http://localhost:8080/api/books/search?keyword=Java&pageNum=1&pageSize=10"
```

### 借阅接口

| 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|
| POST | /api/borrows/{bookId} | 借阅图书 | 已认证 |
| PUT | /api/borrows/return/{recordId} | 归还图书 | 已认证 |
| PUT | /api/borrows/renew/{recordId} | 续借图书 | 已认证 |
| GET | /api/borrows/my | 我的借阅记录 | 已认证 |
| GET | /api/borrows | 全部借阅记录 | ADMIN |
| GET | /api/borrows/overdue | 逾期记录 | ADMIN |
| GET | /api/borrows/statistics | 借阅统计 | ADMIN |

### 用户管理接口

| 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|
| GET | /api/users | 用户列表 | ADMIN |
| GET | /api/users/{id} | 用户详情 | ADMIN |
| POST | /api/users | 创建管理员 | ADMIN |
| PUT | /api/users/status/{id} | 更新用户状态 | ADMIN |

## 快速开始

### 环境要求

- JDK 1.8+
- Maven 3.6+

### 启动方式

**方式一：Maven 启动**
```bash
cd d:\my_project\trae-solo\book-manage
mvn spring-boot:run
```

**方式二：打包后运行**
```bash
mvn clean package
java -jar target/book-manage-1.0.0.jar
```

### 访问地址

| 服务 | 地址 | 说明 |
|------|------|------|
| API 服务 | http://localhost:8080/api | 接口根路径 |
| H2 Console | http://localhost:8080/api/h2-console | 数据库控制台 |

**H2 Console 登录信息：**
- JDBC URL: `jdbc:h2:file:./data/bookdb`
- 用户名: `sa`
- 密码: （空）

### 测试账号

| 用户名 | 密码 | 角色 |
|--------|------|------|
| admin | 123456 | 管理员 |
| reader1 | 123456 | 普通读者 |
| reader2 | 123456 | 普通读者 |

### 运行测试

```bash
# 运行所有测试
mvn test

# 运行指定测试类
mvn test -Dtest=UserServiceTest

# 查看测试覆盖率报告（需配置 jacoco 插件）
mvn test jacoco:report
```

## 关键特性说明

### 1. Lambda 与 Stream API 的应用

项目中大量使用 Java 8 的 Lambda 表达式和 Stream API 进行数据处理：

```java
// 获取所有分类并去重排序
public List<String> getAllCategories() {
    List<Book> books = list(new QueryWrapper<Book>()
        .eq("deleted", 0).select("DISTINCT category"));
    return books.stream()
            .map(Book::getCategory)
            .filter(Objects::nonNull)
            .filter(cat -> !cat.isEmpty())
            .distinct()
            .sorted()
            .collect(Collectors.toList());
}

// 统计热门图书
Map<Long, Long> bookBorrowCount = list().stream()
        .collect(Collectors.groupingBy(
            BorrowRecord::getBookId, 
            Collectors.counting()
        ));
```

### 2. MyBatis-Plus 的使用

- 继承 `BaseMapper<T>` 获得通用 CRUD 能力
- 继承 `ServiceImpl<M, T>` 获得通用 Service 能力
- 使用 `QueryWrapper` / `LambdaQueryWrapper` 构建查询条件
- 分页插件自动处理分页逻辑
- 逻辑删除自动注入

### 3. 事务管理

```java
@Transactional(rollbackFor = Exception.class)
public BorrowRecord borrowBook(Long userId, Long bookId) {
    // 1. 检查是否已借阅
    // 2. 扣减库存
    // 3. 创建借阅记录
    // 任意一步失败都会回滚
}
```

### 4. 安全机制

- 密码使用 BCrypt 加密存储
- JWT 无状态认证，支持分布式部署
- 基于角色的方法级权限控制 `@PreAuthorize("hasRole('ADMIN')")`
- CORS 跨域支持

## 常见问题

**Q: H2 数据库文件在哪里？**
A: 数据库文件存储在项目根目录的 `data/` 文件夹下，删除该文件夹可以重置数据库。

**Q: 如何修改 JWT 密钥和有效期？**
A: 在 `application.yml` 中修改 `jwt.secret` 和 `jwt.expiration` 配置。

**Q: 如何查看 SQL 执行日志？**
A: MyBatis-Plus 已配置 SQL 日志输出，启动后可以在控制台看到完整的 SQL 语句和参数。

**Q: 如何切换到其他数据库？**
A: 修改 `pom.xml` 中的数据库驱动依赖和 `application.yml` 中的数据源配置即可。
