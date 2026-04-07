-- ========================================
-- 修复所有增强功能表的字段问题（兼容版本）
-- 为继承 BaseEntity 的实体类对应的表添加必要字段
-- 执行前请先备份数据库！
-- ========================================

USE campus_example;

-- ========================================
-- 1. 修复 campus_user_behavior 表
-- ========================================

-- 检查并添加 create_user 字段
SET @col_exists = 0;
SELECT COUNT(*) INTO @col_exists
FROM information_schema.COLUMNS
WHERE TABLE_SCHEMA = 'campus_example'
  AND TABLE_NAME = 'campus_user_behavior'
  AND COLUMN_NAME = 'create_user';

SET @sql = IF(@col_exists = 0,
    'ALTER TABLE `campus_user_behavior` ADD COLUMN `create_user` varchar(64) DEFAULT NULL COMMENT ''创建者'' AFTER `create_time`',
    'SELECT ''create_user already exists in campus_user_behavior'' as message');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 检查并添加 del_flag 字段
SET @col_exists = 0;
SELECT COUNT(*) INTO @col_exists
FROM information_schema.COLUMNS
WHERE TABLE_SCHEMA = 'campus_example'
  AND TABLE_NAME = 'campus_user_behavior'
  AND COLUMN_NAME = 'del_flag';

SET @sql = IF(@col_exists = 0,
    'ALTER TABLE `campus_user_behavior` ADD COLUMN `del_flag` bit(1) DEFAULT b''0'' COMMENT ''逻辑删除(1:已删除，0:未删除)'' AFTER `create_user`',
    'SELECT ''del_flag already exists in campus_user_behavior'' as message');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- ========================================
-- 2. 修复 campus_message 表
-- ========================================

SET @col_exists = 0;
SELECT COUNT(*) INTO @col_exists
FROM information_schema.COLUMNS
WHERE TABLE_SCHEMA = 'campus_example'
  AND TABLE_NAME = 'campus_message'
  AND COLUMN_NAME = 'create_user';

SET @sql = IF(@col_exists = 0,
    'ALTER TABLE `campus_message` ADD COLUMN `create_user` varchar(64) DEFAULT NULL COMMENT ''创建者'' AFTER `create_time`',
    'SELECT ''create_user already exists in campus_message'' as message');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- ========================================
-- 3. 修复 campus_user_follow 表
-- ========================================

SET @col_exists = 0;
SELECT COUNT(*) INTO @col_exists
FROM information_schema.COLUMNS
WHERE TABLE_SCHEMA = 'campus_example'
  AND TABLE_NAME = 'campus_user_follow'
  AND COLUMN_NAME = 'create_user';

SET @sql = IF(@col_exists = 0,
    'ALTER TABLE `campus_user_follow` ADD COLUMN `create_user` varchar(64) DEFAULT NULL COMMENT ''创建者'' AFTER `update_time`',
    'SELECT ''create_user already exists in campus_user_follow'' as message');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- ========================================
-- 4. 修复 campus_search_history 表
-- ========================================

SET @col_exists = 0;
SELECT COUNT(*) INTO @col_exists
FROM information_schema.COLUMNS
WHERE TABLE_SCHEMA = 'campus_example'
  AND TABLE_NAME = 'campus_search_history'
  AND COLUMN_NAME = 'create_user';

SET @sql = IF(@col_exists = 0,
    'ALTER TABLE `campus_search_history` ADD COLUMN `create_user` varchar(64) DEFAULT NULL COMMENT ''创建者'' AFTER `update_time`',
    'SELECT ''create_user already exists in campus_search_history'' as message');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- ========================================
-- 5. 修复 campus_content_collect 表
-- ========================================

SET @col_exists = 0;
SELECT COUNT(*) INTO @col_exists
FROM information_schema.COLUMNS
WHERE TABLE_SCHEMA = 'campus_example'
  AND TABLE_NAME = 'campus_content_collect'
  AND COLUMN_NAME = 'create_user';

SET @sql = IF(@col_exists = 0,
    'ALTER TABLE `campus_content_collect` ADD COLUMN `create_user` varchar(64) DEFAULT NULL COMMENT ''创建者'' AFTER `create_time`',
    'SELECT ''create_user already exists in campus_content_collect'' as message');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- ========================================
-- 6. 修复 campus_recommend_record 表
-- ========================================

-- 添加 create_user
SET @col_exists = 0;
SELECT COUNT(*) INTO @col_exists
FROM information_schema.COLUMNS
WHERE TABLE_SCHEMA = 'campus_example'
  AND TABLE_NAME = 'campus_recommend_record'
  AND COLUMN_NAME = 'create_user';

SET @sql = IF(@col_exists = 0,
    'ALTER TABLE `campus_recommend_record` ADD COLUMN `create_user` varchar(64) DEFAULT NULL COMMENT ''创建者'' AFTER `create_time`',
    'SELECT ''create_user already exists in campus_recommend_record'' as message');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 添加 del_flag
SET @col_exists = 0;
SELECT COUNT(*) INTO @col_exists
FROM information_schema.COLUMNS
WHERE TABLE_SCHEMA = 'campus_example'
  AND TABLE_NAME = 'campus_recommend_record'
  AND COLUMN_NAME = 'del_flag';

SET @sql = IF(@col_exists = 0,
    'ALTER TABLE `campus_recommend_record` ADD COLUMN `del_flag` bit(1) DEFAULT b''0'' COMMENT ''逻辑删除(1:已删除，0:未删除)'' AFTER `create_user`',
    'SELECT ''del_flag already exists in campus_recommend_record'' as message');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- ========================================
-- 验证修复结果
-- ========================================
SELECT '修复完成！以下是各表的字段信息：' as message;

SELECT 'campus_user_behavior' as table_name;
SHOW COLUMNS FROM campus_user_behavior;

SELECT 'campus_message' as table_name;
SHOW COLUMNS FROM campus_message;

SELECT 'campus_user_follow' as table_name;
SHOW COLUMNS FROM campus_user_follow;

SELECT 'campus_search_history' as table_name;
SHOW COLUMNS FROM campus_search_history;

SELECT 'campus_content_collect' as table_name;
SHOW COLUMNS FROM campus_content_collect;

SELECT 'campus_recommend_record' as table_name;
SHOW COLUMNS FROM campus_recommend_record;
