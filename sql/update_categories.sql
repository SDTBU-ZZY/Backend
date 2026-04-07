-- 更新分类顺序和名称
-- 执行日期: 2026-04-03

-- 1. 将"吐槽"从综合墙移到表白墙下，并调整顺序
UPDATE `campus_category`
SET `parent_id` = 123, `order_num` = 3
WHERE `category_id` = 1644309825320181762 AND `category_name` = '吐槽';

-- 2. 将"分享墙"改名为"学习墙"
UPDATE `campus_category`
SET `category_name` = '学习墙', `slug` = 'study'
WHERE `category_id` = 1465662542308495361 AND `category_name` = '分享墙';

-- 3. 将"日常分享"改名为"考研分享"
UPDATE `campus_category`
SET `category_name` = '考研分享', `slug` = 'postgraduate_sharing'
WHERE `category_id` = 1602336520042287105 AND `category_name` = '日常分享';

-- 4. 在学习墙下添加"组队交流"分类
INSERT INTO `campus_category`
(`category_id`, `category_name`, `parent_id`, `order_num`, `slug`, `description`, `type`, `icon`, `status`, `del_flag`, `create_time`, `create_user`)
VALUES
(1777000000000000001, '组队交流', 1465662542308495361, 3, 'team_communication', '组队学习交流', 'N', 'system', '0', b'0', NOW(), 1);

-- 验证更新结果
SELECT category_id, category_name, parent_id, order_num, slug
FROM campus_category
WHERE category_id IN (1644309825320181762, 1465662542308495361, 1602336520042287105, 1777000000000000001)
   OR parent_id IN (123, 1465662542308495361)
ORDER BY parent_id, order_num;
