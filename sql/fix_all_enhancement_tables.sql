-- ========================================
-- 修复所有增强功能表的字段问题
-- 为继承 BaseEntity 的实体类对应的表添加必要字段
-- ========================================

USE campus_example;

-- ========================================
-- 1. 修复 campus_user_behavior 表
-- ========================================
ALTER TABLE `campus_user_behavior`
ADD COLUMN IF NOT EXISTS `create_user` varchar(64) DEFAULT NULL COMMENT '创建者' AFTER `create_time`,
ADD COLUMN IF NOT EXISTS `del_flag` bit(1) DEFAULT b'0' COMMENT '逻辑删除(1:已删除，0:未删除)' AFTER `create_user`;

-- ========================================
-- 2. 修复 campus_message 表（已有 del_flag，检查 create_user）
-- ========================================
ALTER TABLE `campus_message`
ADD COLUMN IF NOT EXISTS `create_user` varchar(64) DEFAULT NULL COMMENT '创建者' AFTER `create_time`;

-- ========================================
-- 3. 修复 campus_user_follow 表
-- ========================================
ALTER TABLE `campus_user_follow`
ADD COLUMN IF NOT EXISTS `create_user` varchar(64) DEFAULT NULL COMMENT '创建者' AFTER `update_time`;

-- ========================================
-- 4. 修复 campus_search_history 表
-- ========================================
ALTER TABLE `campus_search_history`
ADD COLUMN IF NOT EXISTS `create_user` varchar(64) DEFAULT NULL COMMENT '创建者' AFTER `update_time`;

-- ========================================
-- 5. 修复 campus_content_collect 表
-- ========================================
ALTER TABLE `campus_content_collect`
ADD COLUMN IF NOT EXISTS `create_user` varchar(64) DEFAULT NULL COMMENT '创建者' AFTER `create_time`;

-- ========================================
-- 6. 修复 campus_recommend_record 表
-- ========================================
ALTER TABLE `campus_recommend_record`
ADD COLUMN IF NOT EXISTS `create_user` varchar(64) DEFAULT NULL COMMENT '创建者' AFTER `create_time`,
ADD COLUMN IF NOT EXISTS `del_flag` bit(1) DEFAULT b'0' COMMENT '逻辑删除(1:已删除，0:未删除)' AFTER `create_user`;

-- ========================================
-- 验证修复结果
-- ========================================
SELECT 'campus_user_behavior' as table_name;
DESC campus_user_behavior;

SELECT 'campus_message' as table_name;
DESC campus_message;

SELECT 'campus_user_follow' as table_name;
DESC campus_user_follow;

SELECT 'campus_search_history' as table_name;
DESC campus_search_history;

SELECT 'campus_content_collect' as table_name;
DESC campus_content_collect;

SELECT 'campus_recommend_record' as table_name;
DESC campus_recommend_record;
