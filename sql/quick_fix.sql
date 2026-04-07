-- ========================================
-- 快速修复脚本 - 添加缺失字段
-- 如果字段已存在会报错，可以忽略
-- 执行前请先备份数据库！
-- ========================================

USE campus_example;

-- 修复 campus_user_behavior 表
ALTER TABLE `campus_user_behavior`
ADD COLUMN `create_user` varchar(64) DEFAULT NULL COMMENT '创建者' AFTER `create_time`;

ALTER TABLE `campus_user_behavior`
ADD COLUMN `del_flag` bit(1) DEFAULT b'0' COMMENT '逻辑删除(1:已删除，0:未删除)' AFTER `create_user`;

-- 修复 campus_message 表
ALTER TABLE `campus_message`
ADD COLUMN `create_user` varchar(64) DEFAULT NULL COMMENT '创建者' AFTER `create_time`;

-- 修复 campus_user_follow 表
ALTER TABLE `campus_user_follow`
ADD COLUMN `create_user` varchar(64) DEFAULT NULL COMMENT '创建者' AFTER `update_time`;

-- 修复 campus_search_history 表
ALTER TABLE `campus_search_history`
ADD COLUMN `create_user` varchar(64) DEFAULT NULL COMMENT '创建者' AFTER `update_time`;

-- 修复 campus_content_collect 表
ALTER TABLE `campus_content_collect`
ADD COLUMN `create_user` varchar(64) DEFAULT NULL COMMENT '创建者' AFTER `create_time`;

-- 修复 campus_recommend_record 表
ALTER TABLE `campus_recommend_record`
ADD COLUMN `create_user` varchar(64) DEFAULT NULL COMMENT '创建者' AFTER `create_time`;

ALTER TABLE `campus_recommend_record`
ADD COLUMN `del_flag` bit(1) DEFAULT b'0' COMMENT '逻辑删除(1:已删除，0:未删除)' AFTER `create_user`;

-- 验证修复
SELECT '修复完成！' as message;
DESC campus_user_behavior;
