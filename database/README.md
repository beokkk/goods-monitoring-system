# 日用品库存与效期管理系统 - 数据库设计文档

## 一、数据库概述

| 项目 | 说明 |
|------|------|
| 数据库名称 | `daily_items_db` |
| 数据库版本 | MySQL 8.0+ |
| 字符集 | utf8mb4 |
| 排序规则 | utf8mb4_unicode_ci |
| 存储引擎 | InnoDB |

---

## 二、ER图（实体关系图）

```
┌─────────────────┐     ┌─────────────────┐     ┌─────────────────┐
│     user        │     │    category     │     │    location     │
│    (用户表)      │     │    (分类表)      │     │   (位置表)       │
├─────────────────┤     ├─────────────────┤     ├─────────────────┤
│ PK id           │     │ PK id           │     │ PK id           │
│ UK phone        │     │ UK name         │     │ UK name         │
│ password        │     │ default_remind  │     └────────┬────────┘
│ nickname        │     └────────┬────────┘              │
│ avatar          │              │                       │
│ role            │              │                       │
│ status          │              │                       │
│ create_time     │              │                       │
└────────┬────────┘              │                       │
         │                       │                       │
         │ 1:N                   │                       │
         ▼                       │                       │
┌─────────────────┐              │                       │
│      item       │◄─────────────┘                       │
│    (物品表)      │◄─────────────────────────────────────┘
├─────────────────┤
│ PK id           │
│ FK user_id      │───────┐
│ name            │       │
│ FK category_id  │───────┤
│ brand           │       │
│ expiry_date     │       │
│ quantity        │       │
│ unit            │       │
│ FK location_id  │───────┤
│ remind_days     │       │
│ status          │       │
│ remark          │       │
│ create_time     │       │
└────────┬────────┘       │
         │                │
         │ 1:N            │
         ▼                │
┌─────────────────┐       │
│  reminder_log   │       │
│  (提醒记录表)    │       │
├─────────────────┤       │
│ PK id           │       │
│ FK item_id      │◄──────┘
│ FK user_id      │◄──────┘
│ remind_time     │
│ type            │
│ is_read         │
│ content         │
└─────────────────┘

┌─────────────────┐     ┌─────────────────┐
│ operation_log   │     │     notice      │
│  (操作日志表)    │     │   (系统公告表)   │
├─────────────────┤     ├─────────────────┤
│ PK id           │     │ PK id           │
│ FK user_id      │     │ title           │
│ user_name       │     │ content         │
│ operation       │     │ type            │
│ content         │     │ is_published    │
│ ip              │     │ publish_time    │
│ create_time     │     │ create_time     │
└─────────────────┘     └─────────────────┘
```

---

## 三、表结构详细说明

### 1. 用户表 (user)

存储系统用户信息，支持普通用户和管理员两种角色。

| 字段名 | 类型 | 约束 | 说明 |
|--------|------|------|------|
| id | BIGINT UNSIGNED | PK, AUTO_INCREMENT | 用户ID |
| phone | VARCHAR(11) | UK, NOT NULL | 手机号，登录账号 |
| password | VARCHAR(255) | NOT NULL | BCrypt加密后的密码 |
| nickname | VARCHAR(50) | NOT NULL | 用户昵称 |
| avatar | VARCHAR(255) | DEFAULT '' | 头像URL |
| role | TINYINT UNSIGNED | NOT NULL, DEFAULT 1 | 1-普通用户, 2-管理员 |
| status | TINYINT UNSIGNED | NOT NULL, DEFAULT 1 | 1-启用, 0-禁用 |
| create_time | DATETIME | DEFAULT CURRENT_TIMESTAMP | 注册时间 |
| update_time | DATETIME | ON UPDATE CURRENT_TIMESTAMP | 更新时间 |

**索引说明：**
- `uk_user_phone`: 手机号唯一索引，用于登录验证
- `idx_user_role`: 角色索引，用于区分用户类型查询
- `idx_user_status`: 状态索引，用于筛选启用/禁用用户

---

### 2. 分类表 (category)

存储物品分类，每个分类有默认的提醒天数。

| 字段名 | 类型 | 约束 | 说明 |
|--------|------|------|------|
| id | INT UNSIGNED | PK, AUTO_INCREMENT | 分类ID |
| name | VARCHAR(50) | UK, NOT NULL | 分类名称 |
| default_remind_days | INT UNSIGNED | NOT NULL, DEFAULT 7 | 默认提醒天数 |
| create_time | DATETIME | DEFAULT CURRENT_TIMESTAMP | 创建时间 |
| update_time | DATETIME | ON UPDATE CURRENT_TIMESTAMP | 更新时间 |

**索引说明：**
- `uk_category_name`: 分类名称唯一索引

---

### 3. 存放位置表 (location)

存储物品的存放位置信息。

| 字段名 | 类型 | 约束 | 说明 |
|--------|------|------|------|
| id | INT UNSIGNED | PK, AUTO_INCREMENT | 位置ID |
| name | VARCHAR(50) | UK, NOT NULL | 位置名称 |
| create_time | DATETIME | DEFAULT CURRENT_TIMESTAMP | 创建时间 |
| update_time | DATETIME | ON UPDATE CURRENT_TIMESTAMP | 更新时间 |

**索引说明：**
- `uk_location_name`: 位置名称唯一索引

---

### 4. 物品表 (item)

核心表，存储用户添加的物品信息。

| 字段名 | 类型 | 约束 | 说明 |
|--------|------|------|------|
| id | BIGINT UNSIGNED | PK, AUTO_INCREMENT | 物品ID |
| user_id | BIGINT UNSIGNED | FK, NOT NULL | 所属用户ID |
| name | VARCHAR(100) | NOT NULL | 物品名称 |
| category_id | INT UNSIGNED | FK, NOT NULL | 分类ID |
| brand | VARCHAR(100) | NULL | 品牌 |
| expiry_date | DATE | NOT NULL | 保质期截止日期 |
| quantity | INT UNSIGNED | NOT NULL, DEFAULT 1 | 当前数量 |
| unit | VARCHAR(20) | NOT NULL | 单位 |
| location_id | INT UNSIGNED | FK, NOT NULL | 存放位置ID |
| remind_days | INT UNSIGNED | NOT NULL, DEFAULT 7 | 提醒提前天数 |
| status | TINYINT UNSIGNED | NOT NULL, DEFAULT 1 | 1-正常, 2-临期, 3-已过期, 4-已用完 |
| remark | VARCHAR(255) | NULL | 备注 |
| create_time | DATETIME | DEFAULT CURRENT_TIMESTAMP | 添加时间 |
| update_time | DATETIME | ON UPDATE CURRENT_TIMESTAMP | 更新时间 |

**索引说明：**
- `idx_item_user_id`: 用户ID索引，查询用户的所有物品
- `idx_item_category_id`: 分类ID索引，按分类筛选
- `idx_item_location_id`: 位置ID索引，按位置筛选
- `idx_item_expiry_date`: 过期日期索引，用于临期/过期查询
- `idx_item_status`: 状态索引，按状态筛选
- `idx_item_user_status`: 复合索引，查询用户的特定状态物品
- `idx_item_user_expiry`: 复合索引，查询用户物品的过期排序

**CHECK约束：**
- `chk_item_quantity`: quantity >= 0
- `chk_item_status`: status IN (1, 2, 3, 4)

**外键约束：**
- `fk_item_user`: ON DELETE CASCADE（用户删除时级联删除物品）
- `fk_item_category`: ON DELETE RESTRICT（分类被引用时禁止删除）
- `fk_item_location`: ON DELETE RESTRICT（位置被引用时禁止删除）

---

### 5. 提醒记录表 (reminder_log)

存储系统发送的提醒记录。

| 字段名 | 类型 | 约束 | 说明 |
|--------|------|------|------|
| id | BIGINT UNSIGNED | PK, AUTO_INCREMENT | 记录ID |
| item_id | BIGINT UNSIGNED | FK, NULL | 关联物品ID（系统公告可为NULL） |
| user_id | BIGINT UNSIGNED | FK, NOT NULL | 接收用户ID |
| remind_time | DATETIME | NOT NULL | 实际提醒推送时间 |
| type | TINYINT UNSIGNED | NOT NULL | 1-临期提醒, 2-过期提醒, 3-系统公告 |
| is_read | TINYINT UNSIGNED | NOT NULL, DEFAULT 0 | 0-未读, 1-已读 |
| content | VARCHAR(500) | NOT NULL | 提醒内容 |
| create_time | DATETIME | DEFAULT CURRENT_TIMESTAMP | 创建时间 |

**索引说明：**
- `idx_reminder_user_id`: 用户ID索引
- `idx_reminder_item_id`: 物品ID索引
- `idx_reminder_is_read`: 已读状态索引
- `idx_reminder_time`: 提醒时间索引
- `idx_reminder_user_read`: 复合索引，查询用户的未读提醒
- `idx_reminder_user_time`: 复合索引，查询用户的提醒时间排序

**CHECK约束：**
- `chk_reminder_type`: type IN (1, 2, 3)

---

### 6. 操作日志表 (operation_log)

记录管理员的操作行为，用于审计。

| 字段名 | 类型 | 约束 | 说明 |
|--------|------|------|------|
| id | BIGINT UNSIGNED | PK, AUTO_INCREMENT | 日志ID |
| user_id | BIGINT UNSIGNED | FK, NULL | 操作用户ID |
| user_name | VARCHAR(50) | NULL | 操作时用户昵称（冗余存储） |
| operation | VARCHAR(50) | NOT NULL | 操作类型 |
| content | VARCHAR(500) | NOT NULL | 操作内容详情 |
| ip | VARCHAR(50) | NULL | 操作IP地址 |
| create_time | DATETIME | DEFAULT CURRENT_TIMESTAMP | 操作时间 |

**索引说明：**
- `idx_oplog_user_id`: 用户ID索引
- `idx_oplog_operation`: 操作类型索引
- `idx_oplog_create_time`: 时间索引
- `idx_oplog_user_time`: 复合索引，查询用户的操作历史

---

### 7. 系统公告表 (notice)

管理员发布的系统公告。

| 字段名 | 类型 | 约束 | 说明 |
|--------|------|------|------|
| id | BIGINT UNSIGNED | PK, AUTO_INCREMENT | 公告ID |
| title | VARCHAR(100) | NOT NULL | 公告标题 |
| content | TEXT | NOT NULL | 公告内容 |
| type | TINYINT UNSIGNED | NOT NULL, DEFAULT 1 | 1-普通, 2-重要 |
| is_published | TINYINT UNSIGNED | NOT NULL, DEFAULT 1 | 0-草稿, 1-已发布 |
| publish_time | DATETIME | NULL | 发布时间 |
| create_time | DATETIME | DEFAULT CURRENT_TIMESTAMP | 创建时间 |
| update_time | DATETIME | ON UPDATE CURRENT_TIMESTAMP | 更新时间 |

**索引说明：**
- `idx_notice_type`: 类型索引
- `idx_notice_published`: 发布状态索引
- `idx_notice_publish_time`: 发布时间索引
- `idx_notice_create_time`: 创建时间索引

**CHECK约束：**
- `chk_notice_type`: type IN (1, 2)

---

## 四、业务规则实现

### 1. 物品状态自动更新规则

| 条件 | 状态值 | 说明 |
|------|--------|------|
| `quantity = 0` | 4 (已用完) | 数量归零时自动标记 |
| `expiry_date < CURDATE()` | 3 (已过期) | 已过保质期 |
| `DATEDIFF(expiry_date, CURDATE()) <= remind_days` AND `> 0` | 2 (临期) | 即将过期 |
| 其他情况 | 1 (正常) | 正常状态 |

### 2. 状态变更优先级

状态变更优先级：**已用完(4) > 已过期(3) > 临期(2) > 正常(1)**

- 当物品被标记为"已用完"或"已丢弃"时，不再触发任何提醒
- 临期物品会在每天定时任务中检查并发送提醒

---

## 五、初始化数据

### 分类数据

| 分类名称 | 默认提醒天数 |
|----------|--------------|
| 食品饮料 | 7天 |
| 药品 | 30天 |
| 化妆品 | 30天 |
| 日用品 | 7天 |
| 保健品 | 30天 |
| 母婴用品 | 30天 |

### 存放位置数据

- 冰箱、客厅、厨房、储物柜、卫生间、卧室、阳台、玄关

### 管理员账号

- 手机号：`admin`
- 密码：`123456`（BCrypt加密）
- 角色：管理员（2）

---

## 六、使用说明

### 1. 执行SQL脚本

```bash
mysql -u root -p < schema.sql
```

或在MySQL客户端中执行：

```sql
source /path/to/schema.sql;
```

### 2. 与后端对接注意事项

- 所有表名和字段名使用下划线命名法（snake_case）
- 接口返回给前端的JSON字段使用驼峰命名法（camelCase）
- 时间字段统一使用 `DATETIME` 类型，格式为 `yyyy-MM-dd HH:mm:ss`
- 状态字段使用 `TINYINT UNSIGNED`，便于前端映射为枚举值

### 3. 常用查询示例

```sql
-- 查询用户的临期物品
SELECT i.*, c.name as category_name, l.name as location_name
FROM item i
LEFT JOIN category c ON i.category_id = c.id
LEFT JOIN location l ON i.location_id = l.id
WHERE i.user_id = ? AND i.status = 2;

-- 查询用户的未读提醒数量
SELECT COUNT(*) FROM reminder_log 
WHERE user_id = ? AND is_read = 0;

-- 更新物品状态（临期检查）
UPDATE item 
SET status = 2 
WHERE status = 1 
  AND quantity > 0 
  AND DATEDIFF(expiry_date, CURDATE()) <= remind_days 
  AND DATEDIFF(expiry_date, CURDATE()) > 0;
```

---

## 七、版本记录

| 版本 | 日期 | 说明 |
|------|------|------|
| 1.0.0 | 2026-03-26 | 初始版本，包含7张核心表 |
