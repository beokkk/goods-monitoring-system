-- 修复邮箱唯一约束问题
-- 执行此脚本移除 user 表 email 字段的唯一约束

USE inventory_system;

-- 1. 先删除唯一约束（如果存在）
ALTER TABLE `user` DROP INDEX IF EXISTS `uk_email`;

-- 2. 添加普通索引（用于查询优化）
ALTER TABLE `user` ADD INDEX `idx_email` (`email`);

-- 3. 验证修改结果
SHOW INDEX FROM `user`;

SELECT '邮箱唯一约束已移除，现在可以正常注册了！' AS message;
