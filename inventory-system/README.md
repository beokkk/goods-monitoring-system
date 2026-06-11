# 日用品库存与效期管理系统

基于Spring Boot 2.7.x + Spring Security + JWT + MyBatis-Plus + MySQL 8.0 + Redis的日用品库存与效期管理后端服务。

## 技术栈

- **Spring Boot 2.7.x** - 核心框架
- **Spring Security** - 安全认证与授权
- **JWT** - Token认证
- **MyBatis-Plus** - ORM框架
- **MySQL 8.0** - 数据库
- **Redis** - 缓存（Token、登录失败计数）
- **Spring Schedule** - 定时任务
- **EasyExcel** - Excel导出
- **Maven** - 构建工具
- **Lombok** - 简化代码

## 项目结构

```
inventory-system/
├── sql/
│   └── schema.sql              # 数据库初始化脚本
├── src/main/java/com/inventory/system/
│   ├── InventorySystemApplication.java  # 启动类
│   ├── common/                 # 通用类
│   │   ├── Constants.java      # 常量定义
│   │   ├── PageResult.java     # 分页结果
│   │   └── Result.java         # 统一响应
│   ├── config/                 # 配置类
│   │   ├── MyBatisPlusConfig.java
│   │   ├── RedisConfig.java
│   │   └── SecurityConfig.java
│   ├── controller/             # 控制器层
│   │   ├── AuthController.java
│   │   ├── CategoryController.java
│   │   ├── ItemController.java
│   │   ├── LocationController.java
│   │   └── ReminderController.java
│   ├── dto/                    # 数据传输对象
│   ├── entity/                 # 实体类
│   ├── exception/              # 异常处理
│   │   └── GlobalExceptionHandler.java
│   ├── mapper/                 # 数据访问层
│   ├── security/               # 安全配置
│   │   ├── JwtAuthenticationFilter.java
│   │   ├── UserDetailsImpl.java
│   │   └── UserDetailsServiceImpl.java
│   ├── service/                # 业务逻辑层
│   │   ├── impl/               # 实现类
│   │   ├── CategoryService.java
│   │   ├── ItemService.java
│   │   ├── LocationService.java
│   │   ├── ReminderService.java
│   │   └── UserService.java
│   ├── task/                   # 定时任务
│   │   └── ExpiryCheckTask.java
│   ├── utils/                  # 工具类
│   │   ├── JwtUtils.java
│   │   ├── RedisUtils.java
│   │   └── SecurityUtils.java
│   └── vo/                     # 视图对象
└── src/main/resources/
    └── application.yml         # 配置文件
```

## 快速开始

### 1. 环境要求

- JDK 1.8+
- Maven 3.6+
- MySQL 8.0
- Redis 5.0+

### 2. 数据库初始化

```bash
# 登录MySQL
mysql -u root -p

# 执行SQL脚本
source sql/schema.sql
```

### 3. 配置修改

编辑 `src/main/resources/application.yml`：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/inventory_system?useUnicode=true&characterEncoding=utf-8&serverTimezone=Asia/Shanghai
    username: your_username
    password: your_password
  redis:
    host: localhost
    port: 6379
    password: your_redis_password  # 如果没有密码，删除此行
```

### 4. 运行项目

```bash
# 编译打包
mvn clean package

# 运行
java -jar target/inventory-system-1.0.0.jar

# 或者使用Maven直接运行
mvn spring-boot:run
```

### 5. 访问接口

- 服务地址: http://localhost:8080
- API文档: http://localhost:8080/swagger-ui.html (如集成Swagger)

## 测试账号

系统初始化时自动创建以下账号：

| 角色 | 用户名 | 密码 |
|------|--------|------|
| 管理员 | admin | admin123 |
| 普通用户 | user | user123 |

## API接口概览

### 认证模块
- `POST /auth/login` - 用户登录
- `POST /auth/register` - 用户注册
- `POST /auth/logout` - 用户登出
- `GET /auth/info` - 获取用户信息
- `PUT /auth/info` - 修改用户信息
- `PUT /auth/password` - 修改密码

### 物品管理模块
- `POST /item` - 新增物品
- `PUT /item/{id}` - 修改物品
- `DELETE /item/{id}` - 删除物品
- `GET /item/{id}` - 获取物品详情
- `GET /item/list` - 获取物品列表
- `POST /item/consume` - 消耗物品
- `POST /item/used-up/{id}` - 标记用完
- `POST /item/discard/{id}` - 丢弃物品
- `GET /item/expiring` - 临期物品列表
- `GET /item/expired` - 已过期物品列表

### 分类管理模块
- `POST /category` - 新增分类
- `PUT /category/{id}` - 修改分类
- `DELETE /category/{id}` - 删除分类
- `GET /category/list` - 分类列表
- `GET /category/{id}` - 分类详情

### 存放位置模块
- `POST /location` - 新增位置
- `PUT /location/{id}` - 修改位置
- `DELETE /location/{id}` - 删除位置
- `GET /location/list` - 位置列表
- `GET /location/{id}` - 位置详情

### 提醒模块
- `GET /reminder/list` - 提醒列表
- `GET /reminder/unread-count` - 未读提醒数量
- `POST /reminder/read/{id}` - 标记已读
- `POST /reminder/read-all` - 全部已读

## 业务规则

1. **物品状态自动更新**
   - 数量 = 0 时自动标记为"已用完"
   - 每日定时任务检查效期，自动更新状态（临期/过期）
   - 已用完/已丢弃的物品不再触发提醒

2. **提醒机制**
   - 基于物品的 remindDays 或分类的默认提醒天数
   - 每日凌晨1点执行效期检查任务
   - 生成提醒记录到 reminder_log 表

3. **登录安全**
   - 密码使用 BCrypt 加密
   - 登录失败5次锁定10分钟
   - JWT Token 有效期24小时

## 特性

- ✅ RESTful API 设计
- ✅ JWT 认证与授权
- ✅ 角色权限控制（ROLE_USER, ROLE_ADMIN）
- ✅ 登录失败锁定机制
- ✅ 定时任务自动检查效期
- ✅ 业务规则自动执行
- ✅ 全局异常处理
- ✅ 统一响应格式

## 许可证

MIT License
