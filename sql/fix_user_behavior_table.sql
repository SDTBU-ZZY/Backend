-- ========================================
-- 修复 campus_user_behavior 表结构
-- 添加缺失的字段：create_user 和 del_flag
-- ========================================

USE campus_example;

-- 添加 create_user 字段
ALTER TABLE `campus_user_behavior`
ADD COLUMN `create_user` varchar(64) DEFAULT NULL COMMENT '创建者' AFTER `create_time`;

-- 添加 del_flag 字段
ALTER TABLE `campus_user_behavior`
ADD COLUMN `del_flag` bit(1) DEFAULT b'0' COMMENT '逻辑删除(1:已删除，0:未删除)' AFTER `create_user`;

-- 验证表结构
DESC campus_user_behavior;
