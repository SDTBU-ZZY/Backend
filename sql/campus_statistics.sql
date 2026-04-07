-- 数据统计分析模块表结构

-- 用户活跃度统计表
CREATE TABLE `campus_user_active` (
  `active_id` bigint(20) NOT NULL COMMENT '统计ID',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `stat_date` date NOT NULL COMMENT '统计日期',
  `login_count` int(11) DEFAULT 0 COMMENT '登录次数',
  `post_count` int(11) DEFAULT 0 COMMENT '发帖数',
  `comment_count` int(11) DEFAULT 0 COMMENT '评论数',
  `like_count` int(11) DEFAULT 0 COMMENT '点赞数',
  `share_count` int(11) DEFAULT 0 COMMENT '分享数',
  `active_duration` int(11) DEFAULT 0 COMMENT '活跃时长(分钟)',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`active_id`),
  UNIQUE KEY `uk_user_date` (`user_id`, `stat_date`),
  KEY `idx_stat_date` (`stat_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户活跃度统计表';

-- 内容统计表
CREATE TABLE `campus_content_stat` (
  `stat_id` bigint(20) NOT NULL COMMENT '统计ID',
  `stat_date` date NOT NULL COMMENT '统计日期',
  `category_id` bigint(20) DEFAULT NULL COMMENT '分类ID',
  `total_count` int(11) DEFAULT 0 COMMENT '内容总数',
  `new_count` int(11) DEFAULT 0 COMMENT '新增数量',
  `view_count` int(11) DEFAULT 0 COMMENT '浏览量',
  `like_count` int(11) DEFAULT 0 COMMENT '点赞量',
  `comment_count` int(11) DEFAULT 0 COMMENT '评论量',
  `share_count` int(11) DEFAULT 0 COMMENT '分享量',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`stat_id`),
  UNIQUE KEY `uk_date_category` (`stat_date`, `category_id`),
  KEY `idx_stat_date` (`stat_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='内容统计表';

-- 系统统计表
CREATE TABLE `campus_system_stat` (
  `stat_id` bigint(20) NOT NULL COMMENT '统计ID',
  `stat_date` date NOT NULL COMMENT '统计日期',
  `total_users` int(11) DEFAULT 0 COMMENT '总用户数',
  `new_users` int(11) DEFAULT 0 COMMENT '新增用户数',
  `active_users` int(11) DEFAULT 0 COMMENT '活跃用户数',
  `total_contents` int(11) DEFAULT 0 COMMENT '总内容数',
  `new_contents` int(11) DEFAULT 0 COMMENT '新增内容数',
  `total_comments` int(11) DEFAULT 0 COMMENT '总评论数',
  `new_comments` int(11) DEFAULT 0 COMMENT '新增评论数',
  `total_views` bigint(20) DEFAULT 0 COMMENT '总浏览量',
  `total_likes` bigint(20) DEFAULT 0 COMMENT '总点赞量',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`stat_id`),
  UNIQUE KEY `uk_stat_date` (`stat_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统统计表';

-- 分类统计表
CREATE TABLE `campus_category_stat` (
  `stat_id` bigint(20) NOT NULL COMMENT '统计ID',
  `category_id` bigint(20) NOT NULL COMMENT '分类ID',
  `stat_date` date NOT NULL COMMENT '统计日期',
  `content_count` int(11) DEFAULT 0 COMMENT '内容数量',
  `view_count` int(11) DEFAULT 0 COMMENT '浏览量',
  `like_count` int(11) DEFAULT 0 COMMENT '点赞量',
  `comment_count` int(11) DEFAULT 0 COMMENT '评论量',
  `user_count` int(11) DEFAULT 0 COMMENT '参与用户数',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`stat_id`),
  UNIQUE KEY `uk_category_date` (`category_id`, `stat_date`),
  KEY `idx_stat_date` (`stat_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='分类统计表';
