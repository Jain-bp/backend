-- 小程序配置相关数据表
-- 创建时间：2025-01-22

-- 1. 轮播图配置表
CREATE TABLE IF NOT EXISTS `miniprogram_banner` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `title` varchar(100) NOT NULL COMMENT '轮播图标题',
  `description` varchar(200) DEFAULT NULL COMMENT '轮播图描述',
  `image_url` varchar(500) NOT NULL COMMENT '图片URL',
  `link_type` varchar(20) DEFAULT 'page' COMMENT '链接类型：page-页面跳转, url-外部链接, none-无链接',
  `link_url` varchar(200) DEFAULT NULL COMMENT '跳转链接',
  `sort_order` int DEFAULT 0 COMMENT '排序顺序，数字越小越靠前',
  `enabled` tinyint(1) DEFAULT 1 COMMENT '是否启用：0-禁用，1-启用',
  `start_time` datetime DEFAULT NULL COMMENT '生效开始时间',
  `end_time` datetime DEFAULT NULL COMMENT '生效结束时间',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `create_by` varchar(50) DEFAULT NULL COMMENT '创建人',
  `update_by` varchar(50) DEFAULT NULL COMMENT '更新人',
  PRIMARY KEY (`id`),
  KEY `idx_enabled_sort` (`enabled`, `sort_order`),
  KEY `idx_time_range` (`start_time`, `end_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='小程序轮播图配置表';

-- 2. 场馆信息配置表
CREATE TABLE IF NOT EXISTS `gym_info_config` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `gym_name` varchar(100) NOT NULL COMMENT '场馆名称',
  `gym_logo` varchar(500) DEFAULT NULL COMMENT '场馆Logo URL',
  `gym_slogan` varchar(200) DEFAULT NULL COMMENT '场馆标语',
  `phone` varchar(20) DEFAULT NULL COMMENT '联系电话',
  `business_hours` varchar(50) DEFAULT NULL COMMENT '营业时间',
  `address` varchar(300) DEFAULT NULL COMMENT '场馆地址',
  `features` json DEFAULT NULL COMMENT '特色服务标签，JSON数组格式',
  `status_text` varchar(50) DEFAULT NULL COMMENT '状态文本，如"在线会员"、"当前空闲"',
  `enabled` tinyint(1) DEFAULT 1 COMMENT '是否启用：0-禁用，1-启用',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `create_by` varchar(50) DEFAULT NULL COMMENT '创建人',
  `update_by` varchar(50) DEFAULT NULL COMMENT '更新人',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='场馆信息配置表';

-- 3. 充值优惠配置表
CREATE TABLE IF NOT EXISTS `recharge_promotion_config` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `title` varchar(100) NOT NULL COMMENT '优惠标题',
  `description` varchar(200) NOT NULL COMMENT '优惠描述',
  `recharge_amount` decimal(10,2) NOT NULL COMMENT '充值金额',
  `bonus_amount` decimal(10,2) NOT NULL COMMENT '赠送金额',
  `discount_rate` decimal(4,2) DEFAULT NULL COMMENT '折扣率，如8.5表示8.5折',
  `sort_order` int DEFAULT 0 COMMENT '排序顺序',
  `enabled` tinyint(1) DEFAULT 1 COMMENT '是否启用：0-禁用，1-启用',
  `start_time` datetime DEFAULT NULL COMMENT '活动开始时间',
  `end_time` datetime DEFAULT NULL COMMENT '活动结束时间',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `create_by` varchar(50) DEFAULT NULL COMMENT '创建人',
  `update_by` varchar(50) DEFAULT NULL COMMENT '更新人',
  PRIMARY KEY (`id`),
  KEY `idx_enabled_sort` (`enabled`, `sort_order`),
  KEY `idx_time_range` (`start_time`, `end_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='充值优惠配置表';

-- 4. 会员卡配置表
CREATE TABLE IF NOT EXISTS `membership_card_config` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `card_name` varchar(100) NOT NULL COMMENT '会员卡名称',
  `card_type` varchar(20) NOT NULL COMMENT '卡片类型：student-学生卡, company-公司卡, freedom-自由卡, etc',
  `price` decimal(10,2) NOT NULL COMMENT '价格',
  `original_price` decimal(10,2) DEFAULT NULL COMMENT '原价',
  `validity_period` varchar(50) NOT NULL COMMENT '有效期描述',
  `validity_days` int DEFAULT NULL COMMENT '有效天数',
  `features` json DEFAULT NULL COMMENT '卡片特色，JSON数组格式',
  `description` varchar(500) DEFAULT NULL COMMENT '卡片描述',
  `background_color` varchar(20) DEFAULT NULL COMMENT '背景颜色/渐变',
  `text_color` varchar(20) DEFAULT '#ffffff' COMMENT '文字颜色',
  `sort_order` int DEFAULT 0 COMMENT '排序顺序',
  `enabled` tinyint(1) DEFAULT 1 COMMENT '是否启用：0-禁用，1-启用',
  `is_recommended` tinyint(1) DEFAULT 0 COMMENT '是否推荐：0-否，1-是',
  `is_hot` tinyint(1) DEFAULT 0 COMMENT '是否热门：0-否，1-是',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `create_by` varchar(50) DEFAULT NULL COMMENT '创建人',
  `update_by` varchar(50) DEFAULT NULL COMMENT '更新人',
  PRIMARY KEY (`id`),
  KEY `idx_enabled_sort` (`enabled`, `sort_order`),
  KEY `idx_card_type` (`card_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='会员卡配置表';

-- 5. 私教卡配置表
CREATE TABLE IF NOT EXISTS `personal_training_card_config` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `card_name` varchar(100) NOT NULL COMMENT '私教卡名称',
  `card_type` varchar(20) NOT NULL COMMENT '卡片类型：personal50-50送3, personal20-20送1, etc',
  `price` decimal(10,2) NOT NULL COMMENT '价格',
  `original_price` decimal(10,2) DEFAULT NULL COMMENT '原价',
  `validity_period` varchar(50) NOT NULL COMMENT '有效期描述',
  `validity_days` int DEFAULT NULL COMMENT '有效天数',
  `total_sessions` int NOT NULL COMMENT '总课程次数',
  `bonus_sessions` int DEFAULT 0 COMMENT '赠送课程次数',
  `available_trainers` json DEFAULT NULL COMMENT '可预约教练，JSON数组格式',
  `course_types` json DEFAULT NULL COMMENT '可用课程类型，JSON数组格式',
  `description` varchar(500) DEFAULT NULL COMMENT '卡片描述',
  `background_color` varchar(20) DEFAULT NULL COMMENT '背景颜色/渐变',
  `text_color` varchar(20) DEFAULT '#ffffff' COMMENT '文字颜色',
  `sort_order` int DEFAULT 0 COMMENT '排序顺序',
  `enabled` tinyint(1) DEFAULT 1 COMMENT '是否启用：0-禁用，1-启用',
  `is_recommended` tinyint(1) DEFAULT 0 COMMENT '是否推荐：0-否，1-是',
  `is_hot` tinyint(1) DEFAULT 0 COMMENT '是否热门：0-否，1-是',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `create_by` varchar(50) DEFAULT NULL COMMENT '创建人',
  `update_by` varchar(50) DEFAULT NULL COMMENT '更新人',
  PRIMARY KEY (`id`),
  KEY `idx_enabled_sort` (`enabled`, `sort_order`),
  KEY `idx_card_type` (`card_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='私教卡配置表';

-- 6. 教练信息配置表
CREATE TABLE IF NOT EXISTS `trainer_config` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `trainer_name` varchar(50) NOT NULL COMMENT '教练姓名',
  `avatar_url` varchar(500) DEFAULT NULL COMMENT '教练头像URL',
  `specialty` varchar(200) DEFAULT NULL COMMENT '专业特长描述',
  `experience` varchar(200) DEFAULT NULL COMMENT '经验描述',
  `introduction` text DEFAULT NULL COMMENT '详细介绍',
  `certifications` json DEFAULT NULL COMMENT '认证资质，JSON数组格式',
  `contact_info` varchar(100) DEFAULT NULL COMMENT '联系方式',
  `sort_order` int DEFAULT 0 COMMENT '排序顺序',
  `enabled` tinyint(1) DEFAULT 1 COMMENT '是否启用：0-禁用，1-启用',
  `is_featured` tinyint(1) DEFAULT 0 COMMENT '是否推荐：0-否，1-是',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `create_by` varchar(50) DEFAULT NULL COMMENT '创建人',
  `update_by` varchar(50) DEFAULT NULL COMMENT '更新人',
  PRIMARY KEY (`id`),
  KEY `idx_enabled_sort` (`enabled`, `sort_order`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='教练信息配置表';

-- 插入初始数据

-- 轮播图初始数据
INSERT INTO `miniprogram_banner` (`title`, `description`, `image_url`, `link_type`, `link_url`, `sort_order`, `enabled`) VALUES
('BlackPink铁馆', '24小时自助健身服务', '/images/banner1.jpg', 'page', '/pages/recharge/recharge', 1, 1),
('充值优惠', '充值999元送451元', '/images/banner2.jpg', 'page', '/pages/recharge/recharge', 2, 1),
('专业教练', '一对一私教服务', '/images/banner3.jpg', 'page', '/pages/trainer/trainer', 3, 1);

-- 场馆信息初始数据
INSERT INTO `gym_info_config` (`gym_name`, `gym_logo`, `gym_slogan`, `phone`, `business_hours`, `address`, `features`, `status_text`, `enabled`) VALUES
('BlackPink铁馆', '/images/logo.png', '自由挥洒友好馆', '18910477653', '00:00 - 23:59', '北京市亦庄经济技术开发区科创十三街凯工大厦3号楼207',
 JSON_ARRAY('24小时自助健身服务', '24小时淋浴', '每分钟0.4元'), '当前空闲', 1);

-- 充值优惠初始数据
INSERT INTO `recharge_promotion_config` (`title`, `description`, `recharge_amount`, `bonus_amount`, `discount_rate`, `sort_order`, `enabled`) VALUES
('充值送优惠', '相当于8.5折！充值399元送71元', 399.00, 71.00, 8.5, 1, 1),
('充值送优惠', '相当于6.8折！充值999元送451元', 999.00, 451.00, 6.8, 2, 1),
('充值送优惠', '相当于5.8折！充值1999元送1401元', 1999.00, 1401.00, 5.8, 3, 1),
('充值送优惠', '相当于5.3折！充值3999元送3456元', 3999.00, 3456.00, 5.3, 4, 1);

-- 会员卡初始数据
INSERT INTO `membership_card_config` (`card_name`, `card_type`, `price`, `original_price`, `validity_period`, `validity_days`, `features`, `description`, `background_color`, `sort_order`, `enabled`, `is_recommended`) VALUES
('学生限时双月特惠600元', 'student', 600.00, 800.00, '60天', 60, JSON_ARRAY('学生专享', '双月特惠', '联系前台'), '学生限时双月特惠，需联系前台办理', 'linear-gradient(135deg, #FFD700, #FFA500)', 1, 1, 1),
('公司共享卡（私信订制）', 'company', 20000.00, 40000.00, '12月', 365, JSON_ARRAY('企业定制', '共享使用', '私信订制'), '企业级健身服务，支持多人共享使用', 'linear-gradient(135deg, #FF6B35, #FF8E53)', 2, 1, 1),
('自由教练30天卡', 'freedom', 999.00, NULL, '30天', 30, JSON_ARRAY('自由选择', '专业指导', '30天有效'), '30天自由教练服务，专业指导训练', 'linear-gradient(135deg, #667eea, #764ba2)', 3, 1, 0);

-- 私教卡初始数据
INSERT INTO `personal_training_card_config` (`card_name`, `card_type`, `price`, `original_price`, `validity_period`, `validity_days`, `total_sessions`, `bonus_sessions`, `available_trainers`, `course_types`, `description`, `background_color`, `sort_order`, `enabled`, `is_recommended`) VALUES
('私教课（50送3）', 'personal50', 20000.00, NULL, '24月', 730, 50, 3, JSON_ARRAY('明明', '昊昊'), JSON_ARRAY('力量训练', '有氧训练', '功能性训练'), '50节私教课程，额外赠送3节', 'linear-gradient(135deg, #FF6B35, #FF8E53)', 1, 1, 1),
('私教课（20送1）', 'personal20', 8000.00, NULL, '12月', 365, 20, 1, JSON_ARRAY('明明', '昊昊'), JSON_ARRAY('力量训练', '有氧训练'), '20节私教课程，额外赠送1节', 'linear-gradient(135deg, #667eea, #764ba2)', 2, 1, 1),
('私教课（10节）', 'personal10', 4500.00, NULL, '6月', 180, 10, 0, JSON_ARRAY('明明', '昊昊'), JSON_ARRAY('力量训练', '有氧训练'), '10节私教课程', 'linear-gradient(135deg, #FF1493, #FF69B4)', 3, 1, 0),
('私教课1节', 'personal1', 450.00, NULL, '1月', 30, 1, 0, JSON_ARRAY('明明', '昊昊'), JSON_ARRAY('力量训练', '有氧训练'), '单节私教课程体验', 'linear-gradient(135deg, #32CD32, #98FB98)', 4, 1, 0);

-- 教练信息初始数据
INSERT INTO `trainer_config` (`trainer_name`, `avatar_url`, `specialty`, `experience`, `introduction`, `certifications`, `contact_info`, `sort_order`, `enabled`, `is_featured`) VALUES
('昊昊', '/images/trainer1.png', '健美运动员，实践经验丰富', '5年专业健身指导经验', '专业健美运动员，擅长力量训练和肌肉塑形，具有丰富的实践经验和理论知识。', JSON_ARRAY('国家健身教练资格证', '健美协会认证'), '微信：haohao_fitness', 1, 1, 1),
('明明', '/images/trainer2.png', '健身评审，减脂增肌', '3年减脂增肌指导经验', '专业健身评审，擅长减脂增肌训练计划制定，帮助会员达到理想身材。', JSON_ARRAY('ACSM认证私人教练', '营养师资格证'), '微信：mingming_fit', 2, 1, 1); 