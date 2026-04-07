-- 完整更新学习墙分类
-- 执行日期: 2026-04-06
-- 说明：将"分享墙"改为"学习墙"，并添加子分类

-- 1. 将"分享墙"改名为"学习墙"
UPDATE `campus_category`
SET `category_name` = '学习墙', `slug` = 'study'
WHERE `category_id` = 1465662542308495361;

-- 2. 将"日常分享"改名为"考研分享"（如果存在）
UPDATE `campus_category`
SET `category_name` = '考研分享', `slug` = 'postgraduate_sharing'
WHERE `category_id` = 1602336520042287105 AND `category_name` = '日常分享';

-- 3. 添加"组队交流"分类（如果不存在）
INSERT IGNORE INTO `campus_category`
(`category_id`, `category_name`, `parent_id`, `order_num`, `slug`, `description`, `type`, `icon`, `status`, `del_flag`, `create_time`, `create_user`)
VALUES
(1777000000000000001, '组队交流', 1465662542308495361, 3, 'team_communication', '组队学习交流', 'N', 'system', '0', b'0', NOW(), 1);

-- 4. 添加"竞赛交流"分类（如果不存在）
INSERT IGNORE INTO `campus_category`
(`category_id`, `category_name`, `parent_id`, `order_num`, `slug`, `description`, `type`, `icon`, `status`, `del_flag`, `create_time`, `create_user`)
VALUES
(1777000000000000002, '竞赛交流', 1465662542308495361, 4, 'competition_communication', '竞赛相关交流讨论', 'N', 'system', '0', b'0', NOW(), 1);

-- 验证更新结果
SELECT category_id, category_name, parent_id, order_num, slug, description
FROM campus_category
WHERE category_id = 1465662542308495361 OR parent_id = 1465662542308495361
ORDER BY parent_id, order_num;
