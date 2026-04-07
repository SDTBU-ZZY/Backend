-- ========================================
-- 完整修复所有增强表的字段
-- 为所有表添加 create_user, update_user, del_flag 字段
-- ========================================

USE campus_example;

-- ========================================
-- 1. 修复消息相关表
-- ========================================

-- campus_message
ALTER TABLE `campus_message`
ADD COLUMN IF NOT EXISTS `create_user` varchar(64) DEFAULT NULL COMMENT '创建者' AFTER `create_time`;

-- campus_message_config
ALTER TABLE `campus_message_config`
ADD COLUMN IF NOT EXISTS `create_user` varchar(64) DEFAULT NULL COMMENT '创建者' AFTER `update_time`,
ADD COLUMN IF NOT EXISTS `del_flag` bit(1) DEFAULT b'0' COMMENT '逻辑删除' AFTER `create_user`;

-- ========================================
-- 2. 修复用户行为相关表
-- ========================================

-- campus_user_behavior
ALTER TABLE `campus_user_behavior`
ADD COLUMN IF NOT EXISTS `create_user` varchar(64) DEFAULT NULL COMMENT '创建者' AFTER `create_time`,
ADD COLUMN IF NOT EXISTS `del_flag` bit(1) DEFAULT b'0' COMMENT '逻辑删除' AFTER `create_user`;

-- campus_user_follow
ALTER TABLE `campus_user_follow`
ADD COLUMN IF NOT EXISTS `create_user` varchar(64) DEFAULT NULL COMMENT '创建者' AFTER `update_time`;

-- campus_search_history
ALTER TABLE `campus_search_history`
ADD COLUMN IF NOT EXISTS `create_user` varchar(64) DEFAULT NULL COMMENT '创建者' AFTER `update_time`;

-- campus_content_collect
ALTER TABLE `campus_content_collect`
ADD COLUMN IF NOT EXISTS `create_user` varchar(64) DEFAULT NULL COMMENT '创建者' AFTER `create_time`;

-- campus_recommend_record
ALTER TABLE `campus_recommend_record`
ADD COLUMN IF NOT EXISTS `create_user` varchar(64) DEFAULT NULL COMMENT '创建者' AFTER `create_time`,
ADD COLUMN IF NOT EXISTS `del_flag` bit(1) DEFAULT b'0' COMMENT '逻辑删除' AFTER `create_user`;

-- ========================================
-- 3. 修复推荐系统相关表
-- ========================================

-- campus_user_preference
ALTER TABLE `campus_user_preference`
ADD COLUMN IF NOT EXISTS `update_user` varchar(64) DEFAULT NULL COMMENT '更新者' AFTER `update_time`;

-- campus_content_hot
ALTER TABLE `campus_content_hot`
ADD COLUMN IF NOT EXISTS `update_user` varchar(64) DEFAULT NULL COMMENT '更新者' AFTER `update_time`;

-- ========================================
-- 4. 修复统计相关表
-- ========================================

-- campus_user_active
ALTER TABLE `campus_user_active`
ADD COLUMN IF NOT EXISTS `create_user` varchar(64) DEFAULT NULL COMMENT '创建者' AFTER `create_time`,
ADD COLUMN IF NOT EXISTS `update_user` varchar(64) DEFAULT NULL COMMENT '更新者' AFTER `update_time`,
ADD COLUMN IF NOT EXISTS `del_flag` bit(1) DEFAULT b'0' COMMENT '逻辑删除' AFTER `update_user`;

-- campus_content_stat
ALTER TABLE `campus_content_stat`
ADD COLUMN IF NOT EXISTS `create_user` varchar(64) DEFAULT NULL COMMENT '创建者' AFTER `create_time`,
ADD COLUMN IF NOT EXISTS `update_user` varchar(64) DEFAULT NULL COMMENT '更新者' AFTER `update_time`,
ADD COLUMN IF NOT EXISTS `del_flag` bit(1) DEFAULT b'0' COMMENT '逻辑删除' AFTER `update_user`;

-- campus_system_stat
ALTER TABLE `campus_system_stat`
ADD COLUMN IF NOT EXISTS `create_user` varchar(64) DEFAULT NULL COMMENT '创建者' AFTER `create_time`,
ADD COLUMN IF NOT EXISTS `update_user` varchar(64) DEFAULT NULL COMMENT '更新者' AFTER `update_time`,
ADD COLUMN IF NOT EXISTS `del_flag` bit(1) DEFAULT b'0' COMMENT '逻辑删除' AFTER `update_user`;

-- campus_category_stat
ALTER TABLE `campus_category_stat`
ADD COLUMN IF NOT EXISTS `create_user` varchar(64) DEFAULT NULL COMMENT '创建者' AFTER `create_time`,
ADD COLUMN IF NOT EXISTS `update_user` varchar(64) DEFAULT NULL COMMENT '更新者' AFTER `update_time`,
ADD COLUMN IF NOT EXISTS `del_flag` bit(1) DEFAULT b'0' COMMENT '逻辑删除' AFTER `update_user`;

-- campus_user_stats
ALTER TABLE `campus_user_stats`
ADD COLUMN IF NOT EXISTS `update_user` varchar(64) DEFAULT NULL COMMENT '更新者' AFTER `update_time`;

-- campus_category_stats
ALTER TABLE `campus_category_stats`
ADD COLUMN IF NOT EXISTS `update_user` varchar(64) DEFAULT NULL COMMENT '更新者' AFTER `update_time`;

-- campus_search_hot
ALTER TABLE `campus_search_hot`
ADD COLUMN IF NOT EXISTS `update_user` varchar(64) DEFAULT NULL COMMENT '更新者' AFTER `update_time`;

-- campus_stats_daily
ALTER TABLE `campus_stats_daily`
ADD COLUMN IF NOT EXISTS `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间' AFTER `create_time`,
ADD COLUMN IF NOT EXISTS `update_user` varchar(64) DEFAULT NULL COMMENT '更新者' AFTER `update_time`;

-- campus_user_active_log
ALTER TABLE `campus_user_active_log`
ADD COLUMN IF NOT EXISTS `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间' AFTER `create_time`,
ADD COLUMN IF NOT EXISTS `update_user` varchar(64) DEFAULT NULL COMMENT '更新者' AFTER `update_time`;

-- ========================================
-- 验证修复结果
-- ========================================

SELECT '========== 修复完成！以下是各表的字段信息 ==========' as message;

SELECT 'campus_message' as table_name;
SHOW COLUMNS FROM campus_message;

SELECT 'campus_user_behavior' as table_name;
SHOW COLUMNS FROM campus_user_behavior;

SELECT 'campus_user_preference' as table_name;
SHOW COLUMNS FROM campus_user_preference;

SELECT 'campus_user_active' as table_name;
SHOW COLUMNS FROM campus_user_active;

SELECT '所有表修复完成！请重启后端服务。' as message;
