-- ========================================
-- 完整修复脚本 - 修复所有缺失字段
-- 执行前请先备份数据库！
-- ========================================

USE campus_example;

-- ========================================
-- 1. 修复 campus_user_behavior 表
-- ========================================
ALTER TABLE `campus_user_behavior`
ADD COLUMN `create_user` varchar(64) DEFAULT NULL COMMENT '创建者' AFTER `create_time`;

ALTER TABLE `campus_user_behavior`
ADD COLUMN `del_flag` bit(1) DEFAULT b'0' COMMENT '逻辑删除(1:已删除，0:未删除)' AFTER `create_user`;

-- ========================================
-- 2. 修复 campus_message 表
-- ========================================
ALTER TABLE `campus_message`
ADD COLUMN `create_user` varchar(64) DEFAULT NULL COMMENT '创建者' AFTER `create_time`;

-- ========================================
-- 3. 修复 campus_message_config 表
-- ========================================
ALTER TABLE `campus_message_config`
ADD COLUMN `create_user` varchar(64) DEFAULT NULL COMMENT '创建者' AFTER `update_time`;

ALTER TABLE `campus_message_config`
ADD COLUMN `del_flag` bit(1) DEFAULT b'0' COMMENT '逻辑删除(1:已删除，0:未删除)' AFTER `create_user`;

-- ========================================
-- 4. 修复 campus_user_follow 表
-- ========================================
ALTER TABLE `campus_user_follow`
ADD COLUMN `create_user` varchar(64) DEFAULT NULL COMMENT '创建者' AFTER `update_time`;

-- ========================================
-- 5. 修复 campus_search_history 表
-- ========================================
ALTER TABLE `campus_search_history`
ADD COLUMN `create_user` varchar(64) DEFAULT NULL COMMENT '创建者' AFTER `update_time`;

-- ========================================
-- 6. 修复 campus_content_collect 表
-- ========================================
ALTER TABLE `campus_content_collect`
ADD COLUMN `create_user` varchar(64) DEFAULT NULL COMMENT '创建者' AFTER `create_time`;

-- ========================================
-- 7. 修复 campus_recommend_record 表
-- ========================================
ALTER TABLE `campus_recommend_record`
ADD COLUMN `create_user` varchar(64) DEFAULT NULL COMMENT '创建者' AFTER `create_time`;

ALTER TABLE `campus_recommend_record`
ADD COLUMN `del_flag` bit(1) DEFAULT b'0' COMMENT '逻辑删除(1:已删除，0:未删除)' AFTER `create_user`;

-- ========================================
-- 8. 修复 campus_user_stats 表
-- ========================================
ALTER TABLE `campus_user_stats`
ADD COLUMN `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间' AFTER `update_time`;

ALTER TABLE `campus_user_stats`
ADD COLUMN `create_user` varchar(64) DEFAULT NULL COMMENT '创建者' AFTER `create_time`;

ALTER TABLE `campus_user_stats`
ADD COLUMN `del_flag` bit(1) DEFAULT b'0' COMMENT '逻辑删除(1:已删除，0:未删除)' AFTER `create_user`;

-- ========================================
-- 9. 修复 campus_content_hot 表
-- ========================================
ALTER TABLE `campus_content_hot`
ADD COLUMN `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间' AFTER `update_time`;

ALTER TABLE `campus_content_hot`
ADD COLUMN `create_user` varchar(64) DEFAULT NULL COMMENT '创建者' AFTER `create_time`;

ALTER TABLE `campus_content_hot`
ADD COLUMN `del_flag` bit(1) DEFAULT b'0' COMMENT '逻辑删除(1:已删除，0:未删除)' AFTER `create_user`;

-- ========================================
-- 10. 修复 campus_user_preference 表
-- ========================================
ALTER TABLE `campus_user_preference`
ADD COLUMN `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间' AFTER `update_time`;

ALTER TABLE `campus_user_preference`
ADD COLUMN `create_user` varchar(64) DEFAULT NULL COMMENT '创建者' AFTER `create_time`;

ALTER TABLE `campus_user_preference`
ADD COLUMN `del_flag` bit(1) DEFAULT b'0' COMMENT '逻辑删除(1:已删除，0:未删除)' AFTER `create_user`;

-- ========================================
-- 11. 修复 campus_search_hot 表
-- ========================================
ALTER TABLE `campus_search_hot`
ADD COLUMN `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间' AFTER `update_time`;

ALTER TABLE `campus_search_hot`
ADD COLUMN `create_user` varchar(64) DEFAULT NULL COMMENT '创建者' AFTER `create_time`;

ALTER TABLE `campus_search_hot`
ADD COLUMN `del_flag` bit(1) DEFAULT b'0' COMMENT '逻辑删除(1:已删除，0:未删除)' AFTER `create_user`;

-- ========================================
-- 12. 修复 campus_stats_daily 表
-- ========================================
ALTER TABLE `campus_stats_daily`
ADD COLUMN `create_user` varchar(64) DEFAULT NULL COMMENT '创建者' AFTER `create_time`;

ALTER TABLE `campus_stats_daily`
ADD COLUMN `del_flag` bit(1) DEFAULT b'0' COMMENT '逻辑删除(1:已删除，0:未删除)' AFTER `create_user`;

-- ========================================
-- 13. 修复 campus_category_stats 表
-- ========================================
ALTER TABLE `campus_category_stats`
ADD COLUMN `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间' AFTER `update_time`;

ALTER TABLE `campus_category_stats`
ADD COLUMN `create_user` varchar(64) DEFAULT NULL COMMENT '创建者' AFTER `create_time`;

ALTER TABLE `campus_category_stats`
ADD COLUMN `del_flag` bit(1) DEFAULT b'0' COMMENT '逻辑删除(1:已删除，0:未删除)' AFTER `create_user`;

-- ========================================
-- 14. 修复 campus_user_active_log 表
-- ========================================
ALTER TABLE `campus_user_active_log`
ADD COLUMN `create_user` varchar(64) DEFAULT NULL COMMENT '创建者' AFTER `create_time`;

ALTER TABLE `campus_user_active_log`
ADD COLUMN `del_flag` bit(1) DEFAULT b'0' COMMENT '逻辑删除(1:已删除，0:未删除)' AFTER `create_user`;

-- ========================================
-- 验证修复结果
-- ========================================
SELECT '========== 修复完成！以下是各表的字段信息 ==========' as message;

SELECT '1. campus_user_behavior' as table_name;
SHOW COLUMNS FROM campus_user_behavior;

SELECT '2. campus_message' as table_name;
SHOW COLUMNS FROM campus_message;

SELECT '3. campus_message_config' as table_name;
SHOW COLUMNS FROM campus_message_config;

SELECT '4. campus_user_follow' as table_name;
SHOW COLUMNS FROM campus_user_follow;

SELECT '5. campus_search_history' as table_name;
SHOW COLUMNS FROM campus_search_history;

SELECT '6. campus_content_collect' as table_name;
SHOW COLUMNS FROM campus_content_collect;

SELECT '7. campus_recommend_record' as table_name;
SHOW COLUMNS FROM campus_recommend_record;

SELECT '修复完成！请重启后端服务。' as message;
