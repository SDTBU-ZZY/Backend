-- ========================================
-- 统计表字段修复脚本
-- 为统计相关表添加 create_user, update_user, del_flag 字段
-- ========================================

USE campus_example;

-- 1. 修复 campus_user_active 表
ALTER TABLE `campus_user_active`
ADD COLUMN `create_user` varchar(64) DEFAULT NULL COMMENT '创建者' AFTER `create_time`,
ADD COLUMN `update_user` varchar(64) DEFAULT NULL COMMENT '更新者' AFTER `update_time`,
ADD COLUMN `del_flag` bit(1) DEFAULT b'0' COMMENT '逻辑删除(1:已删除，0:未删除)' AFTER `update_user`;

-- 2. 修复 campus_content_stat 表
ALTER TABLE `campus_content_stat`
ADD COLUMN `create_user` varchar(64) DEFAULT NULL COMMENT '创建者' AFTER `create_time`,
ADD COLUMN `update_user` varchar(64) DEFAULT NULL COMMENT '更新者' AFTER `update_time`,
ADD COLUMN `del_flag` bit(1) DEFAULT b'0' COMMENT '逻辑删除' AFTER `update_user`;

-- 3. 修复 campus_system_stat 表
ALTER TABLE `campus_system_stat`
ADD COLUMN `create_user` varchar(64) DEFAULT NULL COMMENT '创建者' AFTER `create_time`,
ADD COLUMN `update_user` varchar(64) DEFAULT NULL COMMENT '更新者' AFTER `update_time`,
ADD COLUMN `del_flag` bit(1) DEFAULT b'0' COMMENT '逻辑删除' AFTER `update_user`;

-- 4. 修复 campus_category_stat 表
ALTER TABLE `campus_category_stat`
ADD COLUMN `create_user` varchar(64) DEFAULT NULL COMMENT '创建者' AFTER `create_time`,
ADD COLUMN `update_user` varchar(64) DEFAULT NULL COMMENT '更新者' AFTER `update_time`,
ADD COLUMN `del_flag` bit(1) DEFAULT b'0' COMMENT '逻辑删除' AFTER `update_user`;

-- 验证修复结果
SELECT '修复完成！以下是各表的字段信息' as message;

SELECT 'campus_user_active' as table_name;
SHOW COLUMNS FROM campus_user_active;

SELECT 'campus_content_stat' as table_name;
SHOW COLUMNS FROM campus_content_stat;

SELECT 'campus_system_stat' as table_name;
SHOW COLUMNS FROM campus_system_stat;

SELECT 'campus_category_stat' as table_name;
SHOW COLUMNS FROM campus_category_stat;

SELECT '所有统计表修复完成！' as message;
