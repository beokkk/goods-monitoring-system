-- 日用品库存与效期管理系统 数据库脚本
-- MySQL 8.0
-- 创建数据库
CREATE DATABASE IF NOT EXISTS inventory_system DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE inventory_system;

-- 1. 用户表
CREATE TABLE IF NOT EXISTS `user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    `username` VARCHAR(50) NOT NULL COMMENT '用户名',
    `password` VARCHAR(255) NOT NULL COMMENT '密码（BCrypt加密）',
    `nickname` VARCHAR(50) DEFAULT NULL COMMENT '昵称',
    `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
    `avatar` VARCHAR(255) DEFAULT NULL COMMENT '头像URL',
    `role` VARCHAR(20) NOT NULL DEFAULT 'ROLE_USER' COMMENT '角色：ROLE_USER/ROLE_ADMIN',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    `login_fail_count` INT DEFAULT 0 COMMENT '登录失败次数',
    `lock_time` DATETIME DEFAULT NULL COMMENT '锁定时间',
    `last_login_time` DATETIME DEFAULT NULL COMMENT '最后登录时间',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`),
    KEY `idx_email` (`email`),
    KEY `idx_role` (`role`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- 2. 分类表
CREATE TABLE IF NOT EXISTS `category` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '分类ID',
    `name` VARCHAR(50) NOT NULL COMMENT '分类名称',
    `icon` VARCHAR(100) DEFAULT NULL COMMENT '图标',
    `default_remind_days` INT DEFAULT 30 COMMENT '默认提醒天数',
    `sort_order` INT DEFAULT 0 COMMENT '排序',
    `user_id` BIGINT DEFAULT NULL COMMENT '用户ID（null为系统默认分类）',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_sort_order` (`sort_order`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='物品分类表';

-- 3. 存放位置表
CREATE TABLE IF NOT EXISTS `location` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '位置ID',
    `name` VARCHAR(50) NOT NULL COMMENT '位置名称',
    `description` VARCHAR(255) DEFAULT NULL COMMENT '描述',
    `user_id` BIGINT DEFAULT NULL COMMENT '用户ID（null为系统默认位置）',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='存放位置表';

-- 4. 物品表
CREATE TABLE IF NOT EXISTS `item` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '物品ID',
    `name` VARCHAR(100) NOT NULL COMMENT '物品名称',
    `category_id` BIGINT NOT NULL COMMENT '分类ID',
    `location_id` BIGINT NOT NULL COMMENT '位置ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `quantity` INT NOT NULL DEFAULT 1 COMMENT '数量',
    `unit` VARCHAR(20) DEFAULT '件' COMMENT '单位',
    `expiry_date` DATE NOT NULL COMMENT '过期日期',
    `remind_days` INT DEFAULT NULL COMMENT '提醒天数（null使用分类默认值）',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1-正常，2-临期，3-已过期，4-已用完，5-已丢弃',
    `purchase_date` DATE DEFAULT NULL COMMENT '购买日期',
    `price` DECIMAL(10,2) DEFAULT NULL COMMENT '价格',
    `brand` VARCHAR(50) DEFAULT NULL COMMENT '品牌',
    `specification` VARCHAR(100) DEFAULT NULL COMMENT '规格',
    `notes` TEXT DEFAULT NULL COMMENT '备注',
    `image_url` VARCHAR(255) DEFAULT NULL COMMENT '图片URL',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_category_id` (`category_id`),
    KEY `idx_location_id` (`location_id`),
    KEY `idx_status` (`status`),
    KEY `idx_expiry_date` (`expiry_date`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='物品表';

-- 5. 提醒记录表
CREATE TABLE IF NOT EXISTS `reminder_log` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '记录ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `item_id` BIGINT NOT NULL COMMENT '物品ID',
    `item_name` VARCHAR(100) NOT NULL COMMENT '物品名称',
    `expiry_date` DATE NOT NULL COMMENT '过期日期',
    `days_remaining` INT NOT NULL COMMENT '剩余天数',
    `remind_type` TINYINT NOT NULL COMMENT '提醒类型：1-临期提醒，2-过期提醒',
    `is_read` TINYINT NOT NULL DEFAULT 0 COMMENT '是否已读：0-未读，1-已读',
    `read_time` DATETIME DEFAULT NULL COMMENT '阅读时间',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_item_id` (`item_id`),
    KEY `idx_is_read` (`is_read`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='提醒记录表';

-- 6. 操作日志表
CREATE TABLE IF NOT EXISTS `operation_log` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '日志ID',
    `user_id` BIGINT DEFAULT NULL COMMENT '用户ID',
    `username` VARCHAR(50) DEFAULT NULL COMMENT '用户名',
    `operation` VARCHAR(100) NOT NULL COMMENT '操作描述',
    `method` VARCHAR(200) NOT NULL COMMENT '请求方法',
    `params` TEXT DEFAULT NULL COMMENT '请求参数',
    `ip` VARCHAR(50) DEFAULT NULL COMMENT 'IP地址',
    `user_agent` VARCHAR(500) DEFAULT NULL COMMENT '浏览器UA',
    `time` INT DEFAULT 0 COMMENT '执行时长(ms)',
    `status` TINYINT DEFAULT 1 COMMENT '状态：0-失败，1-成功',
    `error_msg` TEXT DEFAULT NULL COMMENT '错误信息',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='操作日志表';

-- 7. 公告表
CREATE TABLE IF NOT EXISTS `announcement` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '公告ID',
    `title` VARCHAR(200) NOT NULL COMMENT '标题',
    `content` TEXT NOT NULL COMMENT '内容',
    `type` TINYINT DEFAULT 1 COMMENT '类型：1-普通，2-重要',
    `is_top` TINYINT DEFAULT 0 COMMENT '是否置顶：0-否，1-是',
    `publish_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
    `publisher_id` BIGINT NOT NULL COMMENT '发布人ID',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (`id`),
    KEY `idx_type` (`type`),
    KEY `idx_is_top` (`is_top`),
    KEY `idx_publish_time` (`publish_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='公告表';

-- 插入默认分类数据
INSERT INTO `category` (`name`, `icon`, `default_remind_days`, `sort_order`, `user_id`) VALUES
('食品', 'food', 30, 1, NULL),
('饮料', 'drink', 30, 2, NULL),
('洗护用品', 'wash', 90, 3, NULL),
('化妆品', 'cosmetics', 180, 4, NULL),
('药品', 'medicine', 30, 5, NULL),
('日用品', 'daily', 60, 6, NULL),
('其他', 'other', 30, 99, NULL);

-- 插入默认位置数据
INSERT INTO `location` (`name`, `description`, `user_id`) VALUES
('冰箱', '冷藏保存', NULL),
('储物柜', '常温存放', NULL),
('卧室', '卧室存放', NULL),
('浴室', '浴室存放', NULL),
('厨房', '厨房存放', NULL),
('客厅', '客厅存放', NULL),
('其他', '其他位置', NULL);

-- 插入管理员账号（密码：admin123，BCrypt加密）
INSERT INTO `user` (`username`, `password`, `nickname`, `email`, `role`, `status`) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EO', '管理员', 'admin@example.com', 'ROLE_ADMIN', 1);

-- 插入测试用户（密码：user123，BCrypt加密）
INSERT INTO `user` (`username`, `password`, `nickname`, `email`, `role`, `status`) VALUES
('user', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EO', '测试用户', 'user@example.com', 'ROLE_USER', 1);
