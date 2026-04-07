-- 在学习墙下添加"竞赛交流"分类（安全版本）
-- 执行日期: 2026-04-06

-- 先删除可能存在的记录（如果存在）
DELETE FROM `campus_category` WHERE `category_id` = 1777000000000000002;

-- 添加"竞赛交流"分类
INSERT INTO `campus_category`
(`category_id`, `category_name`, `parent_id`, `order_num`, `slug`, `description`, `type`, `icon`, `status`, `del_flag`, `create_time`, `create_user`)
VALUES
(1777000000000000002, '竞赛交流', 1465662542308495361, 3, 'competition_communication', '竞赛相关交流讨论', 'N', 'system', '0', b'0', NOW(), 1);

-- 验证添加结果
SELECT category_id, category_name, parent_id, order_num, slug, description
FROM campus_category
WHERE parent_id = 1465662542308495361
ORDER BY order_num;
