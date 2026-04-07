-- 查询学习墙及其子分类
SELECT category_id, category_name, parent_id, order_num, slug, description, del_flag
FROM campus_category
WHERE category_id = 1465662542308495361 OR parent_id = 1465662542308495361
ORDER BY parent_id, order_num;
