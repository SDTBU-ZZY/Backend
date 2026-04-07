-- =============================================
-- 校园信息墙推荐系统 - 测试数据
-- 用于毕设演示，确保推荐算法有足够数据运行
-- =============================================

-- 0. 在管理后台菜单中添加"推荐管理"菜单项
INSERT INTO `sys_menu` (`menu_id`, `menu_name`, `parent_id`, `order_num`, `path`, `component`, `query`, `is_frame`, `is_cache`, `menu_type`, `visible`, `status`, `perms`, `icon`, `remark`, `del_flag`, `create_time`, `update_user`, `update_time`, `create_user`)
VALUES (2001001, '推荐管理', 1597918884311171073, 1, 'recommend', 'campus/recommend/index', NULL, 1, 0, 'C', '0', '0', 'campus:recommend:list', 'star', '推荐系统管理', b'0', NOW(), 1, NOW(), 1);

-- 为管理员角色(role_id=1)和普通角色(role_id=2)分配推荐管理菜单权限
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES (1, 2001001);
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES (2, 2001001);

-- 1. 插入模拟用户（密码均为 123456 的BCrypt加密）
INSERT INTO `sys_user` (`user_id`, `user_name`, `nick_name`, `email`, `phonenumber`, `sex`, `avatar`, `password`, `status`, `del_flag`, `create_time`)
VALUES
(1001, 'zhangsan', '张三', 'zhangsan@campus.edu', '13800001001', '0', 'https://img0.baidu.com/it/u=1183896628,1403534286&fm=253&fmt=auto&app=138&f=PNG', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', b'0', '2025-09-01 08:00:00'),
(1002, 'lisi', '李四', 'lisi@campus.edu', '13800001002', '1', 'https://img0.baidu.com/it/u=1183896628,1403534286&fm=253&fmt=auto&app=138&f=PNG', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', b'0', '2025-09-01 08:00:00'),
(1003, 'wangwu', '王五', 'wangwu@campus.edu', '13800001003', '0', 'https://img0.baidu.com/it/u=1183896628,1403534286&fm=253&fmt=auto&app=138&f=PNG', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', b'0', '2025-09-02 09:00:00'),
(1004, 'zhaoliu', '赵六', 'zhaoliu@campus.edu', '13800001004', '1', 'https://img0.baidu.com/it/u=1183896628,1403534286&fm=253&fmt=auto&app=138&f=PNG', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', b'0', '2025-09-03 10:00:00'),
(1005, 'sunqi', '孙七', 'sunqi@campus.edu', '13800001005', '0', 'https://img0.baidu.com/it/u=1183896628,1403534286&fm=253&fmt=auto&app=138&f=PNG', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', b'0', '2025-09-04 11:00:00');

-- 为新用户分配普通用户角色
INSERT INTO `sys_user_role` (`user_id`, `role_id`) VALUES
(1001, 2), (1002, 2), (1003, 2), (1004, 2), (1005, 2);

-- 2. 插入更多标签
INSERT INTO `campus_tag` (`tag_id`, `tag_name`, `description`, `status`, `del_flag`, `create_time`, `create_user`) VALUES
(10, '校园生活', '校园日常生活分享', '0', b'0', '2025-09-01 08:00:00', 1),
(11, '学习交流', '学习方法与经验交流', '0', b'0', '2025-09-01 08:00:00', 1),
(12, '美食推荐', '校园及周边美食', '0', b'0', '2025-09-01 08:00:00', 1),
(13, '运动健身', '体育运动与健身', '0', b'0', '2025-09-01 08:00:00', 1),
(14, '求助', '寻求帮助', '0', b'0', '2025-09-01 08:00:00', 1),
(15, '二手交易', '闲置物品交易', '0', b'0', '2025-09-01 08:00:00', 1),
(16, '考研考公', '考研考公经验分享', '0', b'0', '2025-09-01 08:00:00', 1),
(17, '社团活动', '社团与校园活动', '0', b'0', '2025-09-01 08:00:00', 1);

-- 3. 插入丰富的内容数据（覆盖多个分类，不同时间段）
-- 表白分类: 1449212758636646402, 日常分享: 1602336520042287105
-- 买卖墙: 1644302999660847105, 综合墙: 1644309509791080449
-- 吐槽: 1644309825320181762, 实习兼职: 1644309673171804161

-- 表白墙内容
INSERT INTO `campus_content` (`content_id`, `user_id`, `category_id`, `content`, `status`, `type`, `file_count`, `love_count`, `is_anonymous`, `del_flag`, `create_time`) VALUES
(2001, 1001, 1449212758636646402, '图书馆三楼靠窗的女生，你每天都在那个位置看书，我鼓起勇气想认识你，可以加个微信吗？', 1, 0, 0, 15, 1, b'0', DATE_SUB(NOW(), INTERVAL 1 DAY)),
(2002, 1002, 1449212758636646402, '致我暗恋了三年的学长：毕业快乐，虽然你不知道我的存在，但你的笑容照亮了我整个大学时光。', 1, 0, 0, 32, 1, b'0', DATE_SUB(NOW(), INTERVAL 2 DAY)),
(2003, 1003, 1449212758636646402, '操场上一起跑步的那个男生，你的耳机掉了一只，我帮你捡了，什么时候来认领呀？', 1, 0, 0, 8, 0, b'0', DATE_SUB(NOW(), INTERVAL 3 DAY)),
(2004, 1004, 1449212758636646402, '食堂二楼卖麻辣烫的小姐姐，你的笑容比麻辣烫还暖，每天中午都想去你那里吃饭。', 1, 0, 0, 21, 1, b'0', DATE_SUB(NOW(), INTERVAL 5 DAY)),
(2005, 1005, 1449212758636646402, '谢谢你在雨天借我伞的同学，伞我放在教学楼A栋保安处了，希望你能看到。', 1, 0, 0, 45, 0, b'0', DATE_SUB(NOW(), INTERVAL 8 HOUR));

-- 日常分享内容
INSERT INTO `campus_content` (`content_id`, `user_id`, `category_id`, `content`, `status`, `type`, `file_count`, `love_count`, `is_anonymous`, `del_flag`, `create_time`) VALUES
(2006, 1001, 1602336520042287105, '今天食堂新出了一个酸菜鱼盖饭，才12块钱，味道绝了！强烈推荐大家去尝尝，在二楼最里面那个窗口。', 1, 0, 0, 28, 0, b'0', DATE_SUB(NOW(), INTERVAL 4 HOUR)),
(2007, 1002, 1602336520042287105, '图书馆旁边新开了一家奶茶店，买一送一活动到月底，他家的杨枝甘露真的很好喝！', 1, 0, 0, 19, 0, b'0', DATE_SUB(NOW(), INTERVAL 1 DAY)),
(2008, 1003, 1602336520042287105, '分享一下我的考研时间表：早上6:30起床，7:00到图书馆，中午休息1小时，晚上10:00回宿舍。坚持了200天，终于上岸了！', 1, 0, 0, 56, 0, b'0', DATE_SUB(NOW(), INTERVAL 2 DAY)),
(2009, 1004, 1602336520042287105, '校园里的樱花开了，太美了！趁着天气好赶紧去拍照吧，推荐南门到图书馆那条路，两边都是樱花树。', 1, 0, 0, 38, 0, b'0', DATE_SUB(NOW(), INTERVAL 6 HOUR)),
(2010, 1005, 1602336520042287105, '宿舍楼下的自动售货机终于修好了！再也不用跑到隔壁楼买水了，感动。', 1, 0, 0, 12, 0, b'0', DATE_SUB(NOW(), INTERVAL 3 DAY));

-- 买卖墙 & 综合墙内容
INSERT INTO `campus_content` (`content_id`, `user_id`, `category_id`, `content`, `status`, `type`, `file_count`, `love_count`, `is_anonymous`, `del_flag`, `create_time`) VALUES
(2011, 1001, 1644302999660847105, '有没有一起打羽毛球的小伙伴？我在体育馆经常一个人练，想找个球友，水平不限！', 1, 0, 0, 9, 0, b'0', DATE_SUB(NOW(), INTERVAL 2 DAY)),
(2012, 1002, 1644302999660847105, '组队参加下周的编程马拉松比赛，目前有两个后端，缺一个前端和一个设计，有兴趣的私聊！', 1, 0, 0, 14, 0, b'0', DATE_SUB(NOW(), INTERVAL 1 DAY)),
(2013, 1003, 1644309509791080449, '有人一起拼车回杭州吗？下周五下午出发，可以分摊油费，大概每人80左右。', 1, 0, 0, 6, 0, b'0', DATE_SUB(NOW(), INTERVAL 12 HOUR));

-- 吐槽内容
INSERT INTO `campus_content` (`content_id`, `user_id`, `category_id`, `content`, `status`, `type`, `file_count`, `love_count`, `is_anonymous`, `del_flag`, `create_time`) VALUES
(2014, 1004, 1644309825320181762, '教学楼的空调什么时候能修好啊？大夏天的上课热得受不了，已经反映了好几次了。', 1, 0, 0, 42, 1, b'0', DATE_SUB(NOW(), INTERVAL 5 HOUR)),
(2015, 1005, 1644309825320181762, '图书馆占座的风气越来越严重了，早上7点去已经没位置了，能不能出个管理办法？', 1, 0, 0, 35, 0, b'0', DATE_SUB(NOW(), INTERVAL 1 DAY)),
(2016, 1001, 1644309825320181762, '校园网什么时候能提速啊？打个视频电话都卡，更别说上网课了。', 1, 0, 0, 27, 1, b'0', DATE_SUB(NOW(), INTERVAL 4 DAY));

-- 实习兼职内容
INSERT INTO `campus_content` (`content_id`, `user_id`, `category_id`, `content`, `status`, `type`, `file_count`, `love_count`, `is_anonymous`, `del_flag`, `create_time`) VALUES
(2017, 1002, 1644309673171804161, '字节跳动暑期实习内推，后端开发岗位，base北京/上海，有意向的同学私聊我拿内推码。', 1, 0, 0, 48, 0, b'0', DATE_SUB(NOW(), INTERVAL 10 HOUR)),
(2018, 1003, 1644309673171804161, '学校旁边的教育机构招周末兼职老师，时薪80-120，教小学数学和英语，有教资优先。', 1, 0, 0, 16, 0, b'0', DATE_SUB(NOW(), INTERVAL 2 DAY)),
(2019, 1004, 1644309673171804161, '分享一下我的秋招经验：投了50家，面了20家，最终拿到3个offer。最重要的是项目经验和算法基础。', 1, 0, 0, 62, 0, b'0', DATE_SUB(NOW(), INTERVAL 3 DAY)),
(2020, 1005, 1602336520042287105, '今天在操场捡到一张校园卡，名字是刘XX，学号2021开头的，失主请联系我领取。', 1, 0, 0, 5, 0, b'0', DATE_SUB(NOW(), INTERVAL 6 HOUR));

-- 4. 插入内容标签关联
INSERT INTO `campus_content_tag` (`content_id`, `tag_id`) VALUES
(2001, 10), (2002, 10), (2003, 10),
(2004, 10), (2004, 12), (2005, 10), (2005, 14),
(2006, 12), (2006, 10), (2007, 12),
(2008, 11), (2008, 16), (2009, 10), (2009, 17),
(2010, 10), (2011, 13), (2012, 11),
(2013, 14), (2014, 14), (2015, 11),
(2016, 14), (2017, 11), (2017, 16),
(2018, 11), (2019, 11), (2019, 16), (2020, 14);

-- 5. 插入评论数据
INSERT INTO `campus_comment` (`comment_id`, `parent_id`, `one_level_id`, `user_id`, `to_user_id`, `content_id`, `co_content`, `del_flag`, `create_time`) VALUES
(3001, 0, NULL, 1002, NULL, 2001, '祝你成功！加油！', b'0', DATE_SUB(NOW(), INTERVAL 1 DAY)),
(3002, 0, NULL, 1003, NULL, 2001, '图书馆三楼确实很多好看的小姐姐', b'0', DATE_SUB(NOW(), INTERVAL 1 DAY)),
(3003, 0, NULL, 1004, NULL, 2002, '好感动，祝福你们', b'0', DATE_SUB(NOW(), INTERVAL 2 DAY)),
(3004, 0, NULL, 1005, NULL, 2002, '学长毕业快乐！', b'0', DATE_SUB(NOW(), INTERVAL 2 DAY)),
(3005, 0, NULL, 1001, NULL, 2002, '暗恋的感觉真的很美好', b'0', DATE_SUB(NOW(), INTERVAL 2 DAY)),
(3006, 0, NULL, 1001, NULL, 2005, '好暖心！', b'0', DATE_SUB(NOW(), INTERVAL 7 HOUR)),
(3007, 0, NULL, 1002, NULL, 2006, '哪个窗口？我也想去试试', b'0', DATE_SUB(NOW(), INTERVAL 3 HOUR)),
(3008, 0, NULL, 1003, NULL, 2006, '确实好吃，我昨天也吃了', b'0', DATE_SUB(NOW(), INTERVAL 2 HOUR)),
(3009, 0, NULL, 1004, NULL, 2006, '12块钱这个价格很良心了', b'0', DATE_SUB(NOW(), INTERVAL 1 HOUR)),
(3010, 0, NULL, 1005, NULL, 2008, '太厉害了！请问用的什么考研资料？', b'0', DATE_SUB(NOW(), INTERVAL 2 DAY)),
(3011, 0, NULL, 1001, NULL, 2008, '坚持200天真的不容易，恭喜上岸！', b'0', DATE_SUB(NOW(), INTERVAL 2 DAY)),
(3012, 0, NULL, 1002, NULL, 2008, '考的哪个学校？能分享一下经验吗？', b'0', DATE_SUB(NOW(), INTERVAL 1 DAY)),
(3013, 0, NULL, 1003, NULL, 2009, '确实很美，我昨天也去拍了', b'0', DATE_SUB(NOW(), INTERVAL 5 HOUR)),
(3014, 0, NULL, 1001, NULL, 2014, '同感！热得受不了', b'0', DATE_SUB(NOW(), INTERVAL 4 HOUR)),
(3015, 0, NULL, 1002, NULL, 2014, '已经反映了无数次了，没人管', b'0', DATE_SUB(NOW(), INTERVAL 3 HOUR)),
(3016, 0, NULL, 1003, NULL, 2014, '建议大家一起写联名信', b'0', DATE_SUB(NOW(), INTERVAL 2 HOUR)),
(3017, 0, NULL, 1005, NULL, 2015, '真的太过分了，书包占座一天都不来', b'0', DATE_SUB(NOW(), INTERVAL 1 DAY)),
(3018, 0, NULL, 1001, NULL, 2017, '求内推码！已私聊', b'0', DATE_SUB(NOW(), INTERVAL 9 HOUR)),
(3019, 0, NULL, 1003, NULL, 2017, '字节的面试难吗？', b'0', DATE_SUB(NOW(), INTERVAL 8 HOUR)),
(3020, 0, NULL, 1004, NULL, 2017, '感谢分享！', b'0', DATE_SUB(NOW(), INTERVAL 7 HOUR)),
(3021, 0, NULL, 1001, NULL, 2019, '50家投递量确实不少，辛苦了', b'0', DATE_SUB(NOW(), INTERVAL 3 DAY)),
(3022, 0, NULL, 1002, NULL, 2019, '算法基础确实很重要，面试必考', b'0', DATE_SUB(NOW(), INTERVAL 2 DAY)),
(3023, 0, NULL, 1005, NULL, 2019, '请问是什么方向的？', b'0', DATE_SUB(NOW(), INTERVAL 2 DAY));

-- 6. 插入点赞数据（构建用户偏好画像）
-- 张三(1001)偏好：表白墙、日常分享
INSERT INTO `campus_content_love` (`user_id`, `content_id`, `create_time`) VALUES
(1001, 2002, DATE_SUB(NOW(), INTERVAL 2 DAY)),
(1001, 2004, DATE_SUB(NOW(), INTERVAL 5 DAY)),
(1001, 2005, DATE_SUB(NOW(), INTERVAL 7 HOUR)),
(1001, 2006, DATE_SUB(NOW(), INTERVAL 3 HOUR)),
(1001, 2009, DATE_SUB(NOW(), INTERVAL 5 HOUR)),
(1001, 2008, DATE_SUB(NOW(), INTERVAL 1 DAY));

-- 李四(1002)偏好：实习兼职、学习交流
INSERT INTO `campus_content_love` (`user_id`, `content_id`, `create_time`) VALUES
(1002, 2008, DATE_SUB(NOW(), INTERVAL 2 DAY)),
(1002, 2017, DATE_SUB(NOW(), INTERVAL 9 HOUR)),
(1002, 2019, DATE_SUB(NOW(), INTERVAL 2 DAY)),
(1002, 2018, DATE_SUB(NOW(), INTERVAL 1 DAY)),
(1002, 2012, DATE_SUB(NOW(), INTERVAL 1 DAY));

-- 王五(1003)偏好：吐槽、综合
INSERT INTO `campus_content_love` (`user_id`, `content_id`, `create_time`) VALUES
(1003, 2014, DATE_SUB(NOW(), INTERVAL 4 HOUR)),
(1003, 2015, DATE_SUB(NOW(), INTERVAL 1 DAY)),
(1003, 2016, DATE_SUB(NOW(), INTERVAL 3 DAY)),
(1003, 2006, DATE_SUB(NOW(), INTERVAL 2 HOUR));

-- 赵六(1004)偏好：表白墙
INSERT INTO `campus_content_love` (`user_id`, `content_id`, `create_time`) VALUES
(1004, 2001, DATE_SUB(NOW(), INTERVAL 1 DAY)),
(1004, 2002, DATE_SUB(NOW(), INTERVAL 2 DAY)),
(1004, 2003, DATE_SUB(NOW(), INTERVAL 3 DAY)),
(1004, 2005, DATE_SUB(NOW(), INTERVAL 6 HOUR));

-- 孙七(1005)偏好：日常分享、美食
INSERT INTO `campus_content_love` (`user_id`, `content_id`, `create_time`) VALUES
(1005, 2006, DATE_SUB(NOW(), INTERVAL 3 HOUR)),
(1005, 2007, DATE_SUB(NOW(), INTERVAL 1 DAY)),
(1005, 2009, DATE_SUB(NOW(), INTERVAL 5 HOUR)),
(1005, 2010, DATE_SUB(NOW(), INTERVAL 2 DAY)),
(1005, 2020, DATE_SUB(NOW(), INTERVAL 5 HOUR));
