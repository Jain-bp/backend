-- 会员卡类型表
CREATE TABLE IF NOT EXISTS member_card_types (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '卡类型ID',
    card_name VARCHAR(100) NOT NULL COMMENT '卡类型名称',
    card_type VARCHAR(20) NOT NULL COMMENT '卡类型：TIMES-次卡，WEEKLY-周卡，MONTHLY-月卡，YEARLY-年卡',
    card_count INT COMMENT '使用次数（次卡专用）',
    validity_days INT COMMENT '有效期天数',
    price DECIMAL(10,2) NOT NULL COMMENT '卡价格',
    description TEXT COMMENT '卡描述',
    features JSON COMMENT '卡特权（JSON格式）',
    status TINYINT DEFAULT 1 COMMENT '状态：1-有效，0-无效',
    sort_order INT DEFAULT 0 COMMENT '排序序号',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员卡类型表';

-- 会员卡记录表
CREATE TABLE IF NOT EXISTS member_cards (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '会员卡ID',
    member_id BIGINT NOT NULL COMMENT '会员ID',
    card_type_id BIGINT NOT NULL COMMENT '卡类型ID',
    card_number VARCHAR(50) UNIQUE NOT NULL COMMENT '卡号',
    card_name VARCHAR(100) NOT NULL COMMENT '卡名称',
    card_type VARCHAR(20) NOT NULL COMMENT '卡类型',
    total_count INT COMMENT '总次数（次卡专用）',
    used_count INT DEFAULT 0 COMMENT '已使用次数',
    remaining_count INT COMMENT '剩余次数',
    purchase_price DECIMAL(10,2) NOT NULL COMMENT '购买价格',
    start_date DATE COMMENT '开始日期',
    expire_date DATE COMMENT '过期日期',
    status VARCHAR(20) DEFAULT 'ACTIVE' COMMENT '状态：ACTIVE-激活，EXPIRED-过期，SUSPENDED-暂停',
    purchase_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '购买时间',
    activate_time DATETIME COMMENT '激活时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_member_id (member_id),
    INDEX idx_card_type_id (card_type_id),
    INDEX idx_card_number (card_number),
    INDEX idx_expire_date (expire_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员卡记录表';

-- 会员卡使用记录表
CREATE TABLE IF NOT EXISTS member_card_usage_records (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '使用记录ID',
    member_id BIGINT NOT NULL COMMENT '会员ID',
    member_card_id BIGINT NOT NULL COMMENT '会员卡ID',
    usage_type VARCHAR(20) NOT NULL COMMENT '使用类型：CHECKIN-签到，TRAINING-训练',
    usage_date DATE NOT NULL COMMENT '使用日期',
    usage_time TIME NOT NULL COMMENT '使用时间',
    device_id VARCHAR(50) COMMENT '设备ID',
    store_id BIGINT COMMENT '门店ID',
    notes TEXT COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_member_id (member_id),
    INDEX idx_member_card_id (member_card_id),
    INDEX idx_usage_date (usage_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员卡使用记录表';

-- 插入示例会员卡类型数据
INSERT INTO member_card_types (card_name, card_type, card_count, validity_days, price, description, features, sort_order) VALUES
-- 次卡类型
('10次体验卡', 'TIMES', 10, 60, 200.00, '10次健身体验，适合初学者', '["免费体测", "器械使用指导"]', 1),
('30次标准卡', 'TIMES', 30, 90, 540.00, '30次健身训练，灵活使用', '["免费体测", "器械使用指导", "淋浴服务"]', 2),
('50次优惠卡', 'TIMES', 50, 120, 850.00, '50次健身训练，更优惠的价格', '["免费体测", "器械使用指导", "淋浴服务", "储物柜使用"]', 3),
('100次超值卡', 'TIMES', 100, 180, 1500.00, '100次健身训练，超值优惠', '["免费体测", "器械使用指导", "淋浴服务", "储物柜使用", "毛巾服务"]', 4),

-- 周卡类型
('单周体验卡', 'WEEKLY', NULL, 7, 88.00, '7天无限次健身体验', '["无限次健身", "器械使用指导"]', 5),
('双周畅练卡', 'WEEKLY', NULL, 14, 158.00, '14天无限次健身训练', '["无限次健身", "器械使用指导", "淋浴服务"]', 6),

-- 月卡类型
('月度标准卡', 'MONTHLY', NULL, 30, 288.00, '30天无限次健身训练', '["无限次健身", "器械使用指导", "淋浴服务", "储物柜使用"]', 7),
('季度优惠卡', 'MONTHLY', NULL, 90, 768.00, '90天无限次健身训练，季度优惠', '["无限次健身", "器械使用指导", "淋浴服务", "储物柜使用", "毛巾服务"]', 8),
('半年畅练卡', 'MONTHLY', NULL, 180, 1380.00, '180天无限次健身训练，半年优惠', '["无限次健身", "器械使用指导", "淋浴服务", "储物柜使用", "毛巾服务", "免费停车"]', 9),

-- 年卡类型
('年度标准卡', 'YEARLY', NULL, 365, 2388.00, '365天无限次健身训练', '["无限次健身", "器械使用指导", "淋浴服务", "储物柜使用", "毛巾服务", "免费停车", "生日特权"]', 10),
('年度VIP卡', 'YEARLY', NULL, 365, 3888.00, '365天VIP健身服务，尊享特权', '["无限次健身", "器械使用指导", "淋浴服务", "储物柜使用", "毛巾服务", "免费停车", "生日特权", "私教体验课", "营养咨询"]', 11),
('终身会员卡', 'YEARLY', NULL, 3650, 9999.00, '10年无限次健身服务，终身会员特权', '["无限次健身", "器械使用指导", "淋浴服务", "储物柜使用", "毛巾服务", "免费停车", "生日特权", "私教体验课", "营养咨询", "专属客服", "优先预约"]', 12); 