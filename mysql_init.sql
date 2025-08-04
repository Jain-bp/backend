CREATE DATABASE IF NOT EXISTS blackpink_gym DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE blackpink_gym;

-- 创建admin表
CREATE TABLE IF NOT EXISTS admin (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码',
    real_name VARCHAR(100) COMMENT '真实姓名',
    email VARCHAR(100) COMMENT '邮箱',
    phone VARCHAR(20) COMMENT '手机号',
    avatar VARCHAR(500) COMMENT '头像',
    role VARCHAR(20) DEFAULT 'ADMIN' COMMENT '角色',
    status INT DEFAULT 1 COMMENT '状态 1-启用 0-禁用',
    last_login_time TIMESTAMP NULL COMMENT '最后登录时间',
    login_ip VARCHAR(50) COMMENT '登录IP',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '逻辑删除 0-未删除 1-已删除',
    KEY idx_username (username),
    KEY idx_status (status),
    KEY idx_deleted (deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='管理员表';

-- 创建member表
CREATE TABLE IF NOT EXISTS member (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    member_no VARCHAR(20) NOT NULL UNIQUE COMMENT '会员编号',
    name VARCHAR(100) NOT NULL COMMENT '姓名',
    phone VARCHAR(20) COMMENT '手机号',
    open_id VARCHAR(100) COMMENT '微信openId',
    gender INT COMMENT '性别 0-未知 1-男 2-女',
    id_card VARCHAR(18) COMMENT '身份证号',
    emergency_contact VARCHAR(100) COMMENT '紧急联系人',
    emergency_phone VARCHAR(20) COMMENT '紧急联系人电话',
    membership_type VARCHAR(20) DEFAULT 'MINUTE' COMMENT '会员类型',
    remaining_minutes INT DEFAULT 0 COMMENT '剩余时间（分钟）',
    times_card_remaining INT DEFAULT 0 COMMENT '次卡剩余次数',
    week_card_expire_time TIMESTAMP NULL COMMENT '周卡到期时间',
    month_card_expire_time TIMESTAMP NULL COMMENT '月卡到期时间',
    year_card_expire_time TIMESTAMP NULL COMMENT '年卡到期时间',
    priority_card_type VARCHAR(20) COMMENT '优先卡类型',
    total_recharge DECIMAL(10,2) DEFAULT 0.00 COMMENT '累计充值',
    membership_expire_time TIMESTAMP NULL COMMENT '会员到期时间',
    status INT DEFAULT 1 COMMENT '状态 1-正常 0-冻结',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '逻辑删除 0-未删除 1-已删除',
    KEY idx_member_no (member_no),
    KEY idx_phone (phone),
    KEY idx_status (status),
    KEY idx_deleted (deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='会员表';

-- 创建recharge_record表
CREATE TABLE IF NOT EXISTS recharge_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    member_id BIGINT NOT NULL COMMENT '会员ID',
    member_no VARCHAR(20) COMMENT '会员编号',
    amount DECIMAL(10,2) NOT NULL COMMENT '充值金额',
    recharge_type VARCHAR(20) NOT NULL COMMENT '充值类型',
    payment_method VARCHAR(20) NOT NULL COMMENT '支付方式',
    description TEXT COMMENT '备注',
    status INT DEFAULT 1 COMMENT '状态 1-成功 0-失败',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '逻辑删除 0-未删除 1-已删除',
    KEY idx_member_id (member_id),
    KEY idx_member_no (member_no),
    KEY idx_status (status),
    KEY idx_deleted (deleted),
    KEY idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='充值记录表';

-- 插入测试数据（使用INSERT IGNORE避免重复插入）
INSERT IGNORE INTO admin (username, password, real_name, role, status, deleted) VALUES 
('admin', '$2a$10$NkurEvZSIPGuLjiTYM6GHe37cPuRZVI5WHGDAoHJNwPV/DAbAAkJC', '超级管理员', 'ADMIN', 1, 0);

-- 插入BlackPink成员测试数据 (gender: 0=未知, 1=男, 2=女)  
INSERT IGNORE INTO member (member_no, name, phone, gender, membership_type, remaining_minutes, status, deleted) VALUES 
('BP001', 'Jennie Kim', '13800138001', 2, 'MONTH', 3000, 1, 0),
('BP002', 'Lisa Manoban', '13800138002', 2, 'MONTH', 3600, 1, 0),
('BP003', 'Rosé Park', '13800138003', 2, 'WEEK', 2400, 1, 0),
('BP004', 'Jisoo Kim', '13800138004', 2, 'YEAR', 12000, 1, 0);

-- 创建充值套餐表
CREATE TABLE IF NOT EXISTS recharge_package (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    name VARCHAR(100) NOT NULL COMMENT '套餐名称',
    type VARCHAR(20) NOT NULL COMMENT '套餐类型：WEEKLY-周卡，MONTHLY-月卡，QUARTERLY-季卡，YEARLY-年卡，TIMES-次卡',
    platform VARCHAR(20) NOT NULL DEFAULT 'ALL' COMMENT '适用平台：WEB-管理后台，MINIPROGRAM-小程序，ALL-全部',
    price DECIMAL(10,2) NOT NULL COMMENT '套餐价格',
    original_price DECIMAL(10,2) NULL COMMENT '原价',
    duration_value INT NULL COMMENT '时长数值',
    duration_unit VARCHAR(10) NULL COMMENT '时长单位：DAY-天，WEEK-周，MONTH-月，YEAR-年，TIMES-次',
    times_value INT NULL COMMENT '次数（仅次卡使用）',
    description VARCHAR(500) NULL COMMENT '套餐描述',
    tag VARCHAR(20) NULL COMMENT '标签：热门、推荐、划算、超值等',
    sort_order INT DEFAULT 0 COMMENT '排序',
    status TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    is_popular BOOLEAN DEFAULT FALSE COMMENT '是否热门',
    is_recommended BOOLEAN DEFAULT FALSE COMMENT '是否推荐',
    min_purchase INT DEFAULT 1 COMMENT '最小购买数量',
    max_purchase INT DEFAULT 10 COMMENT '最大购买数量',
    valid_days INT NULL COMMENT '套餐有效期（天）',
    discount_rate DECIMAL(5,2) NULL COMMENT '折扣率',
    start_time DATETIME NULL COMMENT '套餐开始时间',
    end_time DATETIME NULL COMMENT '套餐结束时间',
    remark TEXT NULL COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '是否删除：0-否，1-是',
    INDEX idx_type (type),
    INDEX idx_platform (platform),
    INDEX idx_status (status),
    INDEX idx_sort_order (sort_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='充值套餐表';

-- 插入初始套餐数据
INSERT IGNORE INTO recharge_package (name, type, platform, price, original_price, duration_value, duration_unit, description, tag, sort_order, is_popular, is_recommended) VALUES
-- 时间套餐
('周卡', 'WEEKLY', 'ALL', 88.00, 120.00, 7, 'DAY', '适合短期体验用户', '热门', 1, TRUE, FALSE),
('月卡', 'MONTHLY', 'ALL', 298.00, 360.00, 30, 'DAY', '最受欢迎的选择', '推荐', 2, FALSE, TRUE),
('季卡', 'QUARTERLY', 'ALL', 798.00, 1080.00, 90, 'DAY', '性价比超高', '划算', 3, FALSE, FALSE),
('年卡', 'YEARLY', 'ALL', 2888.00, 4320.00, 365, 'DAY', '超值年度套餐', '超值', 4, FALSE, FALSE),

-- 次数套餐
('体验次卡', 'TIMES', 'ALL', 168.00, 200.00, NULL, 'TIMES', '新手体验专享', '新人', 5, FALSE, FALSE),
('基础次卡', 'TIMES', 'ALL', 588.00, 800.00, NULL, 'TIMES', '灵活使用，不限时间', '灵活', 6, FALSE, FALSE),
('超值次卡', 'TIMES', 'ALL', 1288.00, 2000.00, NULL, 'TIMES', '大容量，更优惠', '超值', 7, FALSE, FALSE),
('VIP次卡', 'TIMES', 'ALL', 2388.00, 4000.00, NULL, 'TIMES', 'VIP专享，尊贵体验', 'VIP', 8, FALSE, FALSE);

-- 更新次数套餐的次数值
UPDATE recharge_package SET times_value = 5 WHERE name = '体验次卡';
UPDATE recharge_package SET times_value = 20 WHERE name = '基础次卡';
UPDATE recharge_package SET times_value = 50 WHERE name = '超值次卡';
UPDATE recharge_package SET times_value = 100 WHERE name = 'VIP次卡';

-- 小程序专属套餐
INSERT IGNORE INTO recharge_package (name, type, platform, price, original_price, duration_value, duration_unit, description, tag, sort_order, is_popular, is_recommended) VALUES
('小程序专享周卡', 'WEEKLY', 'MINIPROGRAM', 78.00, 88.00, 7, 'DAY', '小程序用户专享优惠', '专享', 11, TRUE, TRUE),
('小程序专享月卡', 'MONTHLY', 'MINIPROGRAM', 268.00, 298.00, 30, 'DAY', '小程序用户月卡优惠', '专享', 12, FALSE, TRUE);

-- 人脸信息表
CREATE TABLE IF NOT EXISTS `face_info` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `member_id` bigint(20) NOT NULL COMMENT '会员ID',
  `face_features` longtext NOT NULL COMMENT '人脸特征数据（Base64编码）',
  `face_image_path` varchar(500) DEFAULT NULL COMMENT '人脸图片路径',
  `confidence_threshold` double DEFAULT 0.8 COMMENT '人脸识别置信度阈值',
  `status` tinyint(4) DEFAULT 1 COMMENT '状态：1-启用，0-禁用',
  `last_recognition_time` datetime DEFAULT NULL COMMENT '最后识别时间',
  `recognition_count` int(11) DEFAULT 0 COMMENT '识别次数',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(4) DEFAULT 0 COMMENT '是否删除：1-已删除，0-未删除',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_member_id` (`member_id`),
  KEY `idx_status` (`status`),
  KEY `idx_deleted` (`deleted`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='人脸信息表';

-- 签到记录表
CREATE TABLE IF NOT EXISTS `checkin_record` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `member_id` bigint(20) NOT NULL COMMENT '会员ID',
  `member_no` varchar(50) NOT NULL COMMENT '会员编号',
  `member_name` varchar(100) NOT NULL COMMENT '会员姓名',
  `checkin_type` varchar(20) NOT NULL COMMENT '签到类型：FACE-刷脸签到，NORMAL-普通签到，CARD-刷卡签到',
  `checkin_time` datetime NOT NULL COMMENT '签到时间',
  `status` tinyint(4) DEFAULT 1 COMMENT '签到状态：1-成功，0-失败',
  `face_confidence` double DEFAULT NULL COMMENT '人脸识别置信度（刷脸签到时使用）',
  `device_info` varchar(200) DEFAULT NULL COMMENT '签到设备信息',
  `ip_address` varchar(50) DEFAULT NULL COMMENT '签到IP地址',
  `location` varchar(200) DEFAULT NULL COMMENT '签到地点',
  `failure_reason` varchar(500) DEFAULT NULL COMMENT '失败原因（签到失败时记录）',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(4) DEFAULT 0 COMMENT '是否删除：1-已删除，0-未删除',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`),
  KEY `idx_member_id` (`member_id`),
  KEY `idx_member_no` (`member_no`),
  KEY `idx_checkin_time` (`checkin_time`),
  KEY `idx_checkin_type` (`checkin_type`),
  KEY `idx_status` (`status`),
  KEY `idx_deleted` (`deleted`),
  KEY `idx_date_member` (`checkin_time`, `member_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='签到记录表';

-- 创建视图：今日签到统计
CREATE OR REPLACE VIEW `v_today_checkin_stats` AS
SELECT 
    COUNT(*) as total_checkins,
    SUM(CASE WHEN checkin_type = 'FACE' THEN 1 ELSE 0 END) as face_checkins,
    SUM(CASE WHEN checkin_type = 'NORMAL' THEN 1 ELSE 0 END) as normal_checkins,
    SUM(CASE WHEN checkin_type = 'CARD' THEN 1 ELSE 0 END) as card_checkins
FROM checkin_record 
WHERE DATE(checkin_time) = CURDATE() 
  AND status = 1 
  AND deleted = 0;

-- 创建视图：会员签到统计
CREATE OR REPLACE VIEW `v_member_checkin_stats` AS
SELECT 
    m.id as member_id,
    m.member_no,
    m.name as member_name,
    COUNT(cr.id) as total_checkins,
    MAX(cr.checkin_time) as last_checkin_time,
    SUM(CASE WHEN cr.checkin_type = 'FACE' THEN 1 ELSE 0 END) as face_checkins,
    SUM(CASE WHEN cr.checkin_type = 'NORMAL' THEN 1 ELSE 0 END) as normal_checkins,
    SUM(CASE WHEN DATE(cr.checkin_time) = CURDATE() THEN 1 ELSE 0 END) as today_checkins
FROM member m
LEFT JOIN checkin_record cr ON m.id = cr.member_id AND cr.status = 1 AND cr.deleted = 0
WHERE m.deleted = 0
GROUP BY m.id, m.member_no, m.name;

SHOW TABLES;
SELECT 'Database and tables created successfully!' AS result; 