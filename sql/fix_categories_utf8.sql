-- 修复分类名称（使用正确的字符集）
-- 执行日期: 2026-04-04

SET NAMES utf8mb4;

-- 1. 将"分享墙"改名为"学习墙"
UPDATE `campus_category`
SET `category_name` = '学习墙', `slug` = 'study'
WHERE `category_id` = 1465662542308495361;

-- 2. 将"日常分享"改名为"考研分享"
UPDATE `campus_category`
SET `category_name` = '考研分享', `slug` = 'postgraduate_sharing'
WHERE `category_id` = 1602336520042287105;

-- 3. 删除"组队交流"分类（如果存在）
DELETE FROM `campus_category`
WHERE `category_id` = 1777000000000000001;

-- 4. 删除"吐槽"分类
DELETE FROM `campus_category`
WHERE `category_id` = 1644309825320181762;

-- 验证更新结果
SELECT category_id, category_name, parent_id, order_num, slug
FROM campus_category
WHERE category_id IN (1465662542308495361, 1602336520042287105)
   OR parent_id = 1465662542308495361
ORDER BY parent_id, order_num;
