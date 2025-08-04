-- 团包相关数据表

-- 1. 团包表
CREATE TABLE `t_group_package` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `package_name` varchar(100) NOT NULL COMMENT '团包名称',
  `package_type` varchar(50) NOT NULL COMMENT '团包类型：TEAM_PACKAGE-团包, TOTAL_TIME_PACKAGE-总计时包, TIME_PERIOD_CARD-时间段次卡',
  `total_amount` decimal(10,2) NOT NULL COMMENT '总金额',
  `total_count` int DEFAULT NULL COMMENT '总次数（次卡类型）',
  `total_minutes` int DEFAULT NULL COMMENT '总分钟数（计时类型）',
  `valid_days` int NOT NULL COMMENT '有效天数',
  `max_members` int NOT NULL DEFAULT 10 COMMENT '最大成员数',
  `description` text COMMENT '套餐描述',
  `features` json COMMENT '特色功能',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '状态：1-启用，0-禁用',
  `sort_order` int NOT NULL DEFAULT 0 COMMENT '排序',
  `is_recommended` tinyint NOT NULL DEFAULT 0 COMMENT '是否推荐：1-是，0-否',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_package_type` (`package_type`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='团包套餐表';

-- 2. 用户团包购买记录表
CREATE TABLE `t_member_group_package` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `member_id` bigint NOT NULL COMMENT '会员ID',
  `group_package_id` bigint NOT NULL COMMENT '团包ID',
  `package_name` varchar(100) NOT NULL COMMENT '团包名称',
  `package_type` varchar(50) NOT NULL COMMENT '团包类型',
  `total_amount` decimal(10,2) NOT NULL COMMENT '购买金额',
  `total_count` int DEFAULT NULL COMMENT '总次数',
  `used_count` int NOT NULL DEFAULT 0 COMMENT '已使用次数',
  `total_minutes` int DEFAULT NULL COMMENT '总分钟数',
  `used_minutes` int NOT NULL DEFAULT 0 COMMENT '已使用分钟数',
  `max_members` int NOT NULL COMMENT '最大成员数',
  `current_members` int NOT NULL DEFAULT 1 COMMENT '当前成员数',
  `expire_date` datetime NOT NULL COMMENT '过期时间',
  `share_token` varchar(64) NOT NULL COMMENT '分享令牌',
  `share_url` varchar(500) COMMENT '分享链接',
  `is_shared` tinyint NOT NULL DEFAULT 0 COMMENT '是否已分享：1-是，0-否',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '状态：1-有效，0-已过期，2-已用完',
  `purchase_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '购买时间',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_share_token` (`share_token`),
  KEY `idx_member_id` (`member_id`),
  KEY `idx_group_package_id` (`group_package_id`),
  KEY `idx_status` (`status`),
  KEY `idx_expire_date` (`expire_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='会员团包购买记录表';

-- 3. 团包成员表
CREATE TABLE `t_group_package_member` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `member_group_package_id` bigint NOT NULL COMMENT '用户团包ID',
  `member_id` bigint NOT NULL COMMENT '成员ID',
  `member_name` varchar(50) NOT NULL COMMENT '成员姓名',
  `member_phone` varchar(20) COMMENT '成员手机号',
  `member_avatar` varchar(500) COMMENT '成员头像',
  `used_count` int NOT NULL DEFAULT 0 COMMENT '已使用次数',
  `used_minutes` int NOT NULL DEFAULT 0 COMMENT '已使用分钟数',
  `join_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '加入时间',
  `bind_ip` varchar(50) COMMENT '绑定时的IP地址',
  `bind_user_agent` varchar(500) COMMENT '绑定时的用户代理',
  `is_owner` tinyint NOT NULL DEFAULT 0 COMMENT '是否为购买者：1-是，0-否',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '状态：1-有效，0-已退出',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_package_member` (`member_group_package_id`, `member_id`),
  KEY `idx_member_id` (`member_id`),
  KEY `idx_member_group_package_id` (`member_group_package_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='团包成员表';

-- 4. 团包使用记录表
CREATE TABLE `t_group_package_usage` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `member_group_package_id` bigint NOT NULL COMMENT '用户团包ID',
  `member_id` bigint NOT NULL COMMENT '使用成员ID',
  `member_name` varchar(50) NOT NULL COMMENT '使用成员姓名',
  `usage_type` varchar(50) NOT NULL COMMENT '使用类型：COUNT-次数，MINUTES-分钟',
  `usage_count` int DEFAULT NULL COMMENT '使用次数',
  `usage_minutes` int DEFAULT NULL COMMENT '使用分钟数',
  `usage_date` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '使用时间',
  `description` varchar(200) COMMENT '使用描述',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_member_group_package_id` (`member_group_package_id`),
  KEY `idx_member_id` (`member_id`),
  KEY `idx_usage_date` (`usage_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='团包使用记录表';

-- 5. 团包分享记录表
CREATE TABLE `t_group_package_share` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `member_group_package_id` bigint NOT NULL COMMENT '用户团包ID',
  `share_token` varchar(64) NOT NULL COMMENT '分享令牌',
  `sharer_id` bigint NOT NULL COMMENT '分享者ID',
  `sharer_name` varchar(50) NOT NULL COMMENT '分享者姓名',
  `visitor_id` bigint DEFAULT NULL COMMENT '访问者ID（绑定后记录）',
  `visitor_name` varchar(50) DEFAULT NULL COMMENT '访问者姓名',
  `visit_ip` varchar(50) NOT NULL COMMENT '访问IP',
  `visit_user_agent` varchar(500) COMMENT '访问用户代理',
  `visit_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '访问时间',
  `is_bound` tinyint NOT NULL DEFAULT 0 COMMENT '是否已绑定：1-是，0-否',
  `bind_time` datetime DEFAULT NULL COMMENT '绑定时间',
  `is_first_hand` tinyint NOT NULL DEFAULT 1 COMMENT '是否第一手分享：1-是，0-否（转发无效）',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_member_group_package_id` (`member_group_package_id`),
  KEY `idx_share_token` (`share_token`),
  KEY `idx_sharer_id` (`sharer_id`),
  KEY `idx_visit_time` (`visit_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='团包分享记录表';

-- 插入示例数据
INSERT INTO `t_group_package` (`package_name`, `package_type`, `total_amount`, `total_count`, `total_minutes`, `valid_days`, `max_members`, `description`, `features`, `sort_order`, `is_recommended`) VALUES
('家庭健身团包', 'TEAM_PACKAGE', 1999.00, 100, NULL, 365, 6, '适合家庭成员共同使用的健身套餐，一年有效期', '["家庭共享", "灵活使用", "专属教练指导"]', 1, 1),
('企业员工团包', 'TEAM_PACKAGE', 4999.00, 300, NULL, 180, 20, '企业员工福利套餐，半年有效期', '["团队建设", "员工福利", "健康管理"]', 2, 1),
('总计时健身包', 'TOTAL_TIME_PACKAGE', 2999.00, NULL, 3600, 365, 8, '总计时健身套餐，60小时自由分配使用', '["时间灵活", "多人共享", "按需使用"]', 3, 0),
('周末时段次卡', 'TIME_PERIOD_CARD', 1599.00, 50, NULL, 90, 4, '周末时段专用次卡，限周六周日使用', '["周末专享", "避开高峰", "性价比高"]', 4, 0),
('VIP企业定制包', 'TEAM_PACKAGE', 9999.00, 500, NULL, 365, 50, 'VIP企业定制健身套餐，专享服务', '["VIP专享", "定制服务", "专属空间"]', 5, 1); 