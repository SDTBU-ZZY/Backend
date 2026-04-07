-- ========================================
-- 校园信息墙系统增强功能数据库设计
-- 方案一：社交增强型
-- ========================================

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ========================================
-- 1. 消息通知系统
-- ========================================

-- ----------------------------
-- Table structure for campus_message
-- ----------------------------
DROP TABLE IF EXISTS `campus_message`;
CREATE TABLE `campus_message` (
  `message_id` bigint NOT NULL COMMENT '消息主键',
  `user_id` bigint NOT NULL COMMENT '接收消息的用户ID',
  `from_user_id` bigint DEFAULT NULL COMMENT '发送消息的用户ID（系统消息为NULL）',
  `message_type` tinyint NOT NULL COMMENT '消息类型：1点赞,2评论,3关注,4系统通知,5@提醒',
  `content_id` bigint DEFAULT NULL COMMENT '关联的内容ID',
  `comment_id` bigint DEFAULT NULL COMMENT '关联的评论ID',
  `message_content` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '消息内容',
  `is_read` tinyint DEFAULT '0' COMMENT '是否已读：0未读,1已读',
  `read_time` datetime DEFAULT NULL COMMENT '阅读时间',
  `del_flag` bit(1) DEFAULT b'0' COMMENT '逻辑删除(1:已删除，0:未删除)',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`message_id`) USING BTREE,
  KEY `idx_user_id` (`user_id`) USING BTREE,
  KEY `idx_from_user_id` (`from_user_id`) USING BTREE,
  KEY `idx_create_time` (`create_time`) USING BTREE,
  KEY `idx_is_read` (`is_read`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='消息通知表';

-- ----------------------------
-- Table structure for campus_message_config
-- ----------------------------
DROP TABLE IF EXISTS `campus_message_config`;
CREATE TABLE `campus_message_config` (
  `config_id` bigint NOT NULL COMMENT '配置主键',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `like_notify` tinyint DEFAULT '1' COMMENT '点赞通知：0关闭,1开启',
  `comment_notify` tinyint DEFAULT '1' COMMENT '评论通知：0关闭,1开启',
  `follow_notify` tinyint DEFAULT '1' COMMENT '关注通知：0关闭,1开启',
  `system_notify` tinyint DEFAULT '1' COMMENT '系统通知：0关闭,1开启',
  `at_notify` tinyint DEFAULT '1' COMMENT '@提醒通知：0关闭,1开启',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`config_id`) USING BTREE,
  UNIQUE KEY `uk_user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户消息通知配置表';

-- ========================================
-- 2. 用户关注/粉丝系统
-- ========================================

-- ----------------------------
-- Table structure for campus_user_follow
-- ----------------------------
DROP TABLE IF EXISTS `campus_user_follow`;
CREATE TABLE `campus_user_follow` (
  `follow_id` bigint NOT NULL COMMENT '关注主键',
  `user_id` bigint NOT NULL COMMENT '关注者用户ID',
  `follow_user_id` bigint NOT NULL COMMENT '被关注者用户ID',
  `status` tinyint DEFAULT '1' COMMENT '关注状态：0取消关注,1已关注',
  `del_flag` bit(1) DEFAULT b'0' COMMENT '逻辑删除(1:已删除，0:未删除)',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '关注时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`follow_id`) USING BTREE,
  UNIQUE KEY `uk_user_follow` (`user_id`, `follow_user_id`) USING BTREE,
  KEY `idx_user_id` (`user_id`) USING BTREE,
  KEY `idx_follow_user_id` (`follow_user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户关注关系表';

-- ----------------------------
-- Table structure for campus_user_stats
-- ----------------------------
DROP TABLE IF EXISTS `campus_user_stats`;
CREATE TABLE `campus_user_stats` (
  `stats_id` bigint NOT NULL COMMENT '统计主键',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `follow_count` int DEFAULT '0' COMMENT '关注数',
  `fans_count` int DEFAULT '0' COMMENT '粉丝数',
  `content_count` int DEFAULT '0' COMMENT '发布内容数',
  `like_count` int DEFAULT '0' COMMENT '获赞数',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`stats_id`) USING BTREE,
  UNIQUE KEY `uk_user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户统计表';

-- ========================================
-- 3. 内容推荐系统
-- ========================================

-- ----------------------------
-- Table structure for campus_user_behavior
-- ----------------------------
DROP TABLE IF EXISTS `campus_user_behavior`;
CREATE TABLE `campus_user_behavior` (
  `behavior_id` bigint NOT NULL COMMENT '行为主键',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `content_id` bigint NOT NULL COMMENT '内容ID',
  `behavior_type` tinyint NOT NULL COMMENT '行为类型：1浏览,2点赞,3评论,4收藏,5分享',
  `duration` int DEFAULT NULL COMMENT '浏览时长（秒）',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '行为时间',
  PRIMARY KEY (`behavior_id`) USING BTREE,
  KEY `idx_user_id` (`user_id`) USING BTREE,
  KEY `idx_content_id` (`content_id`) USING BTREE,
  KEY `idx_create_time` (`create_time`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户行为记录表';

-- ----------------------------
-- Table structure for campus_content_hot
-- ----------------------------
DROP TABLE IF EXISTS `campus_content_hot`;
CREATE TABLE `campus_content_hot` (
  `hot_id` bigint NOT NULL COMMENT '热度主键',
  `content_id` bigint NOT NULL COMMENT '内容ID',
  `hot_score` decimal(10,2) DEFAULT '0.00' COMMENT '热度分数',
  `view_count` int DEFAULT '0' COMMENT '浏览量',
  `like_count` int DEFAULT '0' COMMENT '点赞数',
  `comment_count` int DEFAULT '0' COMMENT '评论数',
  `share_count` int DEFAULT '0' COMMENT '分享数',
  `collect_count` int DEFAULT '0' COMMENT '收藏数',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`hot_id`) USING BTREE,
  UNIQUE KEY `uk_content_id` (`content_id`) USING BTREE,
  KEY `idx_hot_score` (`hot_score`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='内容热度表';

-- ----------------------------
-- Table structure for campus_user_preference
-- ----------------------------
DROP TABLE IF EXISTS `campus_user_preference`;
CREATE TABLE `campus_user_preference` (
  `preference_id` bigint NOT NULL COMMENT '偏好主键',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `category_id` bigint NOT NULL COMMENT '分类ID',
  `tag_id` bigint DEFAULT NULL COMMENT '标签ID',
  `preference_score` decimal(10,2) DEFAULT '0.00' COMMENT '偏好分数',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`preference_id`) USING BTREE,
  KEY `idx_user_id` (`user_id`) USING BTREE,
  KEY `idx_category_id` (`category_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户偏好表';

-- ----------------------------
-- Table structure for campus_recommend_record
-- ----------------------------
DROP TABLE IF EXISTS `campus_recommend_record`;
CREATE TABLE `campus_recommend_record` (
  `record_id` bigint NOT NULL COMMENT '记录主键',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `content_id` bigint NOT NULL COMMENT '推荐的内容ID',
  `recommend_type` tinyint NOT NULL COMMENT '推荐类型：1协同过滤,2内容推荐,3热门推荐,4新内容推荐',
  `recommend_score` decimal(10,2) DEFAULT '0.00' COMMENT '推荐分数',
  `is_clicked` tinyint DEFAULT '0' COMMENT '是否点击：0未点击,1已点击',
  `click_time` datetime DEFAULT NULL COMMENT '点击时间',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '推荐时间',
  PRIMARY KEY (`record_id`) USING BTREE,
  KEY `idx_user_id` (`user_id`) USING BTREE,
  KEY `idx_content_id` (`content_id`) USING BTREE,
  KEY `idx_create_time` (`create_time`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='推荐记录表';

-- ========================================
-- 4. 搜索功能增强
-- ========================================

-- ----------------------------
-- Table structure for campus_search_history
-- ----------------------------
DROP TABLE IF EXISTS `campus_search_history`;
CREATE TABLE `campus_search_history` (
  `history_id` bigint NOT NULL COMMENT '历史主键',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `keyword` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '搜索关键词',
  `search_count` int DEFAULT '1' COMMENT '搜索次数',
  `del_flag` bit(1) DEFAULT b'0' COMMENT '逻辑删除(1:已删除，0:未删除)',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`history_id`) USING BTREE,
  KEY `idx_user_id` (`user_id`) USING BTREE,
  KEY `idx_keyword` (`keyword`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='搜索历史表';

-- ----------------------------
-- Table structure for campus_search_hot
-- ----------------------------
DROP TABLE IF EXISTS `campus_search_hot`;
CREATE TABLE `campus_search_hot` (
  `hot_id` bigint NOT NULL COMMENT '热搜主键',
  `keyword` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '搜索关键词',
  `search_count` int DEFAULT '0' COMMENT '搜索次数',
  `hot_score` decimal(10,2) DEFAULT '0.00' COMMENT '热度分数',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`hot_id`) USING BTREE,
  UNIQUE KEY `uk_keyword` (`keyword`) USING BTREE,
  KEY `idx_hot_score` (`hot_score`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='热门搜索表';

-- ========================================
-- 5. 数据统计分析
-- ========================================

-- ----------------------------
-- Table structure for campus_stats_daily
-- ----------------------------
DROP TABLE IF EXISTS `campus_stats_daily`;
CREATE TABLE `campus_stats_daily` (
  `stats_id` bigint NOT NULL COMMENT '统计主键',
  `stats_date` date NOT NULL COMMENT '统计日期',
  `new_user_count` int DEFAULT '0' COMMENT '新增用户数',
  `active_user_count` int DEFAULT '0' COMMENT '活跃用户数',
  `new_content_count` int DEFAULT '0' COMMENT '新增内容数',
  `new_comment_count` int DEFAULT '0' COMMENT '新增评论数',
  `total_view_count` int DEFAULT '0' COMMENT '总浏览量',
  `total_like_count` int DEFAULT '0' COMMENT '总点赞数',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`stats_id`) USING BTREE,
  UNIQUE KEY `uk_stats_date` (`stats_date`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='每日数据统计表';

-- ----------------------------
-- Table structure for campus_category_stats
-- ----------------------------
DROP TABLE IF EXISTS `campus_category_stats`;
CREATE TABLE `campus_category_stats` (
  `stats_id` bigint NOT NULL COMMENT '统计主键',
  `category_id` bigint NOT NULL COMMENT '分类ID',
  `content_count` int DEFAULT '0' COMMENT '内容数量',
  `view_count` int DEFAULT '0' COMMENT '浏览量',
  `like_count` int DEFAULT '0' COMMENT '点赞数',
  `comment_count` int DEFAULT '0' COMMENT '评论数',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`stats_id`) USING BTREE,
  UNIQUE KEY `uk_category_id` (`category_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='分类统计表';

-- ----------------------------
-- Table structure for campus_user_active_log
-- ----------------------------
DROP TABLE IF EXISTS `campus_user_active_log`;
CREATE TABLE `campus_user_active_log` (
  `log_id` bigint NOT NULL COMMENT '日志主键',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `active_date` date NOT NULL COMMENT '活跃日期',
  `login_count` int DEFAULT '0' COMMENT '登录次数',
  `action_count` int DEFAULT '0' COMMENT '操作次数',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`log_id`) USING BTREE,
  UNIQUE KEY `uk_user_date` (`user_id`, `active_date`) USING BTREE,
  KEY `idx_active_date` (`active_date`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户活跃日志表';

-- ========================================
-- 6. 收藏功能
-- ========================================

-- ----------------------------
-- Table structure for campus_content_collect
-- ----------------------------
DROP TABLE IF EXISTS `campus_content_collect`;
CREATE TABLE `campus_content_collect` (
  `collect_id` bigint NOT NULL COMMENT '收藏主键',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `content_id` bigint NOT NULL COMMENT '内容ID',
  `del_flag` bit(1) DEFAULT b'0' COMMENT '逻辑删除(1:已删除，0:未删除)',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '收藏时间',
  PRIMARY KEY (`collect_id`) USING BTREE,
  UNIQUE KEY `uk_user_content` (`user_id`, `content_id`) USING BTREE,
  KEY `idx_user_id` (`user_id`) USING BTREE,
  KEY `idx_content_id` (`content_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='内容收藏表';

SET FOREIGN_KEY_CHECKS = 1;
