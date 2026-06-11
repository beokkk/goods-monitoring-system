-- ========================================================
-- 日用品库存与效期管理系统 - MySQL 8.0+ 数据库脚本
-- 创建日期: 2026-03-26
-- 版本: 1.0.0
-- ========================================================

-- 创建数据库（如果不存在）
CREATE DATABASE IF NOT EXISTS `daily_items_db` 
CHARACTER SET utf8mb4 
COLLATE utf8mb4_unicode_ci;

USE `daily_items_db`;

-- ========================================================
-- 1. 用户表 (user)
-- 存储系统用户信息，包括普通用户和管理员
-- ========================================================
DROP TABLE IF EXISTS `user`;

CREATE TABLE `user` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '用户ID，主键自增',
    `phone` VARCHAR(11) NOT NULL COMMENT '手机号，唯一标识',
    `password` VARCHAR(255) NOT NULL COMMENT '密码，BCrypt加密存储',
    `nickname` VARCHAR(50) NOT NULL COMMENT '用户昵称',
    `avatar` VARCHAR(255) DEFAULT '' COMMENT '头像URL，默认为空',
    `role` TINYINT UNSIGNED NOT NULL DEFAULT 1 COMMENT '角色：1-普通用户，2-管理员',
    `status` TINYINT UNSIGNED NOT NULL DEFAULT 1 COMMENT '状态：1-启用，0-禁用',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_phone` (`phone`),
    KEY `idx_user_role` (`role`),
    KEY `idx_user_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- ========================================================
-- 2. 分类表 (category)
-- 存储物品分类信息，每个分类有默认提醒天数
-- ========================================================
DROP TABLE IF EXISTS `category`;

CREATE TABLE `category` (
    `id` INT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '分类ID，主键自增',
    `name` VARCHAR(50) NOT NULL COMMENT '分类名称，唯一',
    `default_remind_days` INT UNSIGNED NOT NULL DEFAULT 7 COMMENT '默认提醒天数（天）',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_category_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='物品分类表';

-- ========================================================
-- 3. 存放位置表 (location)
-- 存储物品的存放位置信息
-- ========================================================
DROP TABLE IF EXISTS `location`;

CREATE TABLE `location` (
    `id` INT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '位置ID，主键自增',
    `name` VARCHAR(50) NOT NULL COMMENT '位置名称，唯一',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_location_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='存放位置表';

-- ========================================================
-- 4. 物品表 (item)
-- 存储用户添加的物品信息，包含效期、数量、状态等
-- ========================================================
DROP TABLE IF EXISTS `item`;

CREATE TABLE `item` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '物品ID，主键自增',
    `user_id` BIGINT UNSIGNED NOT NULL COMMENT '所属用户ID，外键关联user.id',
    `name` VARCHAR(100) NOT NULL COMMENT '物品名称',
    `category_id` INT UNSIGNED NOT NULL COMMENT '分类ID，外键关联category.id',
    `brand` VARCHAR(100) DEFAULT NULL COMMENT '品牌（可选）',
    `expiry_date` DATE NOT NULL COMMENT '保质期截止日期',
    `quantity` INT UNSIGNED NOT NULL DEFAULT 1 COMMENT '当前数量，必须≥0',
    `unit` VARCHAR(20) NOT NULL COMMENT '单位（如：个、瓶、盒）',
    `location_id` INT UNSIGNED NOT NULL COMMENT '存放位置ID，外键关联location.id',
    `remind_days` INT UNSIGNED NOT NULL DEFAULT 7 COMMENT '提醒提前天数',
    `status` TINYINT UNSIGNED NOT NULL DEFAULT 1 COMMENT '状态：1-正常，2-临期，3-已过期，4-已用完',
    `remark` VARCHAR(255) DEFAULT NULL COMMENT '备注',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '添加时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_item_user_id` (`user_id`),
    KEY `idx_item_category_id` (`category_id`),
    KEY `idx_item_location_id` (`location_id`),
    KEY `idx_item_expiry_date` (`expiry_date`),
    KEY `idx_item_status` (`status`),
    KEY `idx_item_user_status` (`user_id`, `status`),
    KEY `idx_item_user_expiry` (`user_id`, `expiry_date`),
    CONSTRAINT `fk_item_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT `fk_item_category` FOREIGN KEY (`category_id`) REFERENCES `category` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT `fk_item_location` FOREIGN KEY (`location_id`) REFERENCES `location` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT `chk_item_quantity` CHECK (`quantity` >= 0),
    CONSTRAINT `chk_item_status` CHECK (`status` IN (1, 2, 3, 4))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='物品表';

-- ========================================================
-- 5. 提醒记录表 (reminder_log)
-- 存储系统发送的提醒记录
-- ========================================================
DROP TABLE IF EXISTS `reminder_log`;

CREATE TABLE `reminder_log` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '记录ID，主键自增',
    `item_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '关联物品ID，外键关联item.id（系统公告可为NULL）',
    `user_id` BIGINT UNSIGNED NOT NULL COMMENT '接收用户ID，外键关联user.id',
    `remind_time` DATETIME NOT NULL COMMENT '实际提醒推送时间',
    `type` TINYINT UNSIGNED NOT NULL COMMENT '提醒类型：1-临期提醒，2-过期提醒，3-系统公告',
    `is_read` TINYINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '是否已读：0-未读，1-已读',
    `content` VARCHAR(500) NOT NULL COMMENT '提醒内容',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_reminder_user_id` (`user_id`),
    KEY `idx_reminder_item_id` (`item_id`),
    KEY `idx_reminder_is_read` (`is_read`),
    KEY `idx_reminder_time` (`remind_time`),
    KEY `idx_reminder_user_read` (`user_id`, `is_read`),
    KEY `idx_reminder_user_time` (`user_id`, `remind_time`),
    CONSTRAINT `fk_reminder_item` FOREIGN KEY (`item_id`) REFERENCES `item` (`id`) ON DELETE SET NULL ON UPDATE CASCADE,
    CONSTRAINT `fk_reminder_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT `chk_reminder_type` CHECK (`type` IN (1, 2, 3))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='提醒记录表';

-- ========================================================
-- 6. 操作日志表 (operation_log)
-- 记录管理员的操作行为，用于审计
-- ========================================================
DROP TABLE IF EXISTS `operation_log`;

CREATE TABLE `operation_log` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '日志ID，主键自增',
    `user_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '操作用户ID，外键关联user.id',
    `user_name` VARCHAR(50) DEFAULT NULL COMMENT '操作时用户昵称（冗余存储，防止用户改名后无法追溯）',
    `operation` VARCHAR(50) NOT NULL COMMENT '操作类型（如：ADD_ITEM, UPDATE_USER, DELETE_CATEGORY）',
    `content` VARCHAR(500) NOT NULL COMMENT '操作内容详情',
    `ip` VARCHAR(50) DEFAULT NULL COMMENT '操作IP地址',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    PRIMARY KEY (`id`),
    KEY `idx_oplog_user_id` (`user_id`),
    KEY `idx_oplog_operation` (`operation`),
    KEY `idx_oplog_create_time` (`create_time`),
    KEY `idx_oplog_user_time` (`user_id`, `create_time`),
    CONSTRAINT `fk_oplog_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='操作日志表';

-- ========================================================
-- 7. 系统公告表 (notice)
-- 管理员发布的系统公告
-- ========================================================
DROP TABLE IF EXISTS `notice`;

CREATE TABLE `notice` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '公告ID，主键自增',
    `title` VARCHAR(100) NOT NULL COMMENT '公告标题',
    `content` TEXT NOT NULL COMMENT '公告内容',
    `type` TINYINT UNSIGNED NOT NULL DEFAULT 1 COMMENT '公告类型：1-普通，2-重要',
    `is_published` TINYINT UNSIGNED NOT NULL DEFAULT 1 COMMENT '是否发布：0-草稿，1-已发布',
    `publish_time` DATETIME DEFAULT NULL COMMENT '发布时间',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_notice_type` (`type`),
    KEY `idx_notice_published` (`is_published`),
    KEY `idx_notice_publish_time` (`publish_time`),
    KEY `idx_notice_create_time` (`create_time`),
    CONSTRAINT `chk_notice_type` CHECK (`type` IN (1, 2))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统公告表';

-- ========================================================
-- 初始化数据
-- ========================================================

-- 1. 插入分类数据
INSERT INTO `category` (`name`, `default_remind_days`) VALUES
('食品饮料', 7),
('药品', 30),
('化妆品', 30),
('日用品', 7),
('保健品', 30),
('母婴用品', 30);

-- 2. 插入存放位置数据
INSERT INTO `location` (`name`) VALUES
('冰箱'),
('客厅'),
('厨房'),
('储物柜'),
('卫生间'),
('卧室'),
('阳台'),
('玄关');

-- 3. 插入管理员账号
-- 密码：123456，使用BCrypt加密后的值（ rounds=10 ）
-- 注意：实际生产环境请重新生成密码
INSERT INTO `user` (`phone`, `password`, `nickname`, `avatar`, `role`, `status`) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EO', '系统管理员', '', 2, 1);

-- 4. 插入示例用户（用于测试）
-- 密码：123456
INSERT INTO `user` (`phone`, `password`, `nickname`, `avatar`, `role`, `status`) VALUES
('13800138000', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EO', '测试用户', '', 1, 1);

-- 5. 插入示例物品数据（用于测试）
INSERT INTO `item` (`user_id`, `name`, `category_id`, `brand`, `expiry_date`, `quantity`, `unit`, `location_id`, `remind_days`, `status`, `remark`) VALUES
(2, '蒙牛纯牛奶', 1, '蒙牛', '2026-04-15', 2, '盒', 1, 7, 1, '早餐用'),
(2, '阿莫西林胶囊', 2, '白云山', '2026-06-20', 1, '盒', 2, 30, 1, '处方药'),
(2, '洗面奶', 3, '欧莱雅', '2026-05-01', 1, '瓶', 5, 30, 2, '男士专用'),
(2, '洗衣液', 4, '蓝月亮', '2027-01-10', 3, '瓶', 4, 7, 1, '促销时购买'),
(2, '过期酸奶', 1, '伊利', '2026-03-01', 1, '瓶', 1, 7, 3, '已过期，待处理');

-- 6. 插入示例提醒记录（用于测试）
INSERT INTO `reminder_log` (`item_id`, `user_id`, `remind_time`, `type`, `is_read`, `content`) VALUES
(3, 2, '2026-03-20 09:00:00', 1, 0, '您的物品"洗面奶"将在12天后过期，请及时使用。'),
(5, 2, '2026-03-01 09:00:00', 2, 1, '您的物品"过期酸奶"已过期，请及时处理。');

-- 7. 插入示例系统公告
INSERT INTO `notice` (`title`, `content`, `type`, `is_published`, `publish_time`) VALUES
('欢迎使用日用品库存与效期管理系统', '感谢您使用本系统！请及时添加您的物品信息，系统将在物品临期或过期时提醒您。', 1, 1, '2026-03-26 00:00:00'),
('系统维护通知', '系统将于本周日凌晨2:00-4:00进行例行维护，期间可能无法访问，请提前做好准备。', 2, 1, '2026-03-25 10:00:00');

-- ========================================================
-- 数据库初始化完成
-- ========================================================
SELECT '数据库初始化完成！' AS message;
