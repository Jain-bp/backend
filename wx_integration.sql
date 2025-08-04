-- 微信小程序集成相关数据库更新脚本
-- 日期: 2024-06-24

-- 为member表添加open_id字段
ALTER TABLE member ADD COLUMN open_id VARCHAR(100) NULL COMMENT '微信openId';

-- 为open_id字段创建索引
CREATE INDEX idx_member_open_id ON member(open_id);

-- 创建微信用户表（可选，用于存储微信用户的详细信息）
CREATE TABLE IF NOT EXISTS wx_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    open_id VARCHAR(100) NOT NULL COMMENT '微信openId',
    union_id VARCHAR(100) NULL COMMENT '微信unionId',
    session_key VARCHAR(100) NULL COMMENT '微信会话密钥',
    nick_name VARCHAR(100) NULL COMMENT '微信昵称',
    avatar_url VARCHAR(500) NULL COMMENT '头像URL',
    gender TINYINT DEFAULT 0 COMMENT '性别：0-未知，1-男，2-女',
    country VARCHAR(50) NULL COMMENT '国家',
    province VARCHAR(50) NULL COMMENT '省份',
    city VARCHAR(50) NULL COMMENT '城市',
    language VARCHAR(20) NULL COMMENT '语言',
    member_id BIGINT NULL COMMENT '关联的会员ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '是否删除：0-否，1-是',
    UNIQUE KEY uk_open_id (open_id),
    INDEX idx_member_id (member_id),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='微信用户表';

-- 创建充值订单表
CREATE TABLE IF NOT EXISTS recharge_order (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    order_no VARCHAR(50) NOT NULL COMMENT '订单号',
    member_id BIGINT NOT NULL COMMENT '会员ID',
    package_id INT NOT NULL COMMENT '套餐ID',
    package_name VARCHAR(100) NOT NULL COMMENT '套餐名称',
    package_type VARCHAR(20) NOT NULL COMMENT '套餐类型：WEEKLY-周卡，MONTHLY-月卡，QUARTERLY-季卡，YEARLY-年卡，TIMES-次卡',
    original_price DECIMAL(10,2) NOT NULL COMMENT '原价',
    discount_amount DECIMAL(10,2) DEFAULT 0 COMMENT '优惠金额',
    final_price DECIMAL(10,2) NOT NULL COMMENT '实付金额',
    payment_method VARCHAR(20) NOT NULL COMMENT '支付方式：wechat-微信支付，balance-余额支付',
    payment_status TINYINT DEFAULT 0 COMMENT '支付状态：0-待支付，1-已支付，2-支付失败，3-已退款',
    wx_trade_no VARCHAR(100) NULL COMMENT '微信交易号',
    coupon_id BIGINT NULL COMMENT '使用的优惠券ID',
    remark TEXT NULL COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    pay_time DATETIME NULL COMMENT '支付时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '是否删除：0-否，1-是',
    UNIQUE KEY uk_order_no (order_no),
    INDEX idx_member_id (member_id),
    INDEX idx_payment_status (payment_status),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='充值订单表';

-- 创建优惠券表
CREATE TABLE IF NOT EXISTS coupon (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    name VARCHAR(100) NOT NULL COMMENT '优惠券名称',
    description TEXT NULL COMMENT '优惠券描述',
    type TINYINT NOT NULL COMMENT '优惠券类型：1-满减券，2-折扣券',
    discount_amount DECIMAL(10,2) NULL COMMENT '减免金额（满减券）',
    discount_rate DECIMAL(5,2) NULL COMMENT '折扣率（折扣券，如0.8表示8折）',
    min_amount DECIMAL(10,2) DEFAULT 0 COMMENT '最低消费金额',
    max_discount DECIMAL(10,2) NULL COMMENT '最大优惠金额（折扣券）',
    total_count INT NOT NULL COMMENT '发行总数',
    used_count INT DEFAULT 0 COMMENT '已使用数量',
    start_time DATETIME NOT NULL COMMENT '有效开始时间',
    end_time DATETIME NOT NULL COMMENT '有效结束时间',
    status TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '是否删除：0-否，1-是',
    INDEX idx_status (status),
    INDEX idx_time_range (start_time, end_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='优惠券表';

-- 创建用户优惠券关联表
CREATE TABLE IF NOT EXISTS member_coupon (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    member_id BIGINT NOT NULL COMMENT '会员ID',
    coupon_id BIGINT NOT NULL COMMENT '优惠券ID',
    status TINYINT DEFAULT 0 COMMENT '状态：0-未使用，1-已使用，2-已过期',
    use_time DATETIME NULL COMMENT '使用时间',
    order_id BIGINT NULL COMMENT '使用的订单ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '获得时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_member_id (member_id),
    INDEX idx_coupon_id (coupon_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员优惠券关联表';

-- 插入测试优惠券数据
INSERT INTO coupon (name, description, type, discount_amount, min_amount, total_count, start_time, end_time) VALUES
('新用户专享券', '新用户注册专享，满200减50', 1, 50.00, 200.00, 1000, '2024-06-01 00:00:00', '2024-12-31 23:59:59'),
('会员专享券', '会员专享优惠，满500减100', 1, 100.00, 500.00, 500, '2024-06-01 00:00:00', '2024-12-31 23:59:59'),
('8折优惠券', '全场8折优惠，最高优惠200元', 2, NULL, 100.00, 200, '2024-06-01 00:00:00', '2024-12-31 23:59:59');

-- 更新8折优惠券的折扣率
UPDATE coupon SET discount_rate = 0.80, max_discount = 200.00 WHERE name = '8折优惠券'; 