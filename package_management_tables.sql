-- 统一套餐管理表
CREATE TABLE IF NOT EXISTS packages (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '套餐ID',
    package_name VARCHAR(100) NOT NULL COMMENT '套餐名称',
    package_type VARCHAR(20) NOT NULL COMMENT '套餐类型：BALANCE-余额充值，MEMBER_CARD-会员卡，TRAINER_COURSE-私教课程',
    package_category VARCHAR(20) COMMENT '套餐分类：TIMES-次卡，WEEKLY-周卡，MONTHLY-月卡，YEARLY-年卡（会员卡专用）',
    
    -- 通用字段
    price DECIMAL(10,2) NOT NULL COMMENT '套餐价格',
    description TEXT COMMENT '套餐描述',
    features JSON COMMENT '套餐特权（JSON格式）',
    
    -- 余额充值专用字段
    amount DECIMAL(10,2) COMMENT '充值金额（余额充值专用）',
    bonus DECIMAL(10,2) DEFAULT 0 COMMENT '赠送金额（余额充值专用）',
    
    -- 会员卡专用字段
    card_count INT COMMENT '使用次数（次卡专用）',
    validity_days INT COMMENT '有效期天数（会员卡专用）',
    
    -- 私教课程专用字段
    course_count INT COMMENT '课程节数（私教课程专用）',
    unit_price DECIMAL(10,2) COMMENT '单节课价格（私教课程专用）',
    course_validity_days INT COMMENT '课程有效期天数（私教课程专用）',
    
    -- 状态和排序
    status TINYINT DEFAULT 1 COMMENT '状态：1-有效，0-无效',
    sort_order INT DEFAULT 0 COMMENT '排序序号',
    is_recommended TINYINT DEFAULT 0 COMMENT '是否推荐：1-推荐，0-普通',
    
    -- 时间字段
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    
    INDEX idx_package_type (package_type),
    INDEX idx_package_category (package_category),
    INDEX idx_status (status),
    INDEX idx_sort_order (sort_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='统一套餐管理表';

-- 系统配置表
CREATE TABLE IF NOT EXISTS system_config (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '配置ID',
    config_key VARCHAR(100) NOT NULL UNIQUE COMMENT '配置键',
    config_value TEXT NOT NULL COMMENT '配置值',
    config_type VARCHAR(20) DEFAULT 'STRING' COMMENT '配置类型：STRING-字符串，NUMBER-数字，BOOLEAN-布尔值，JSON-JSON对象',
    description TEXT COMMENT '配置描述',
    category VARCHAR(50) DEFAULT 'GENERAL' COMMENT '配置分类',
    is_system TINYINT DEFAULT 0 COMMENT '是否系统配置：1-系统配置，0-业务配置',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    
    INDEX idx_config_key (config_key),
    INDEX idx_category (category)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统配置表';

-- 插入示例套餐数据
INSERT INTO packages (package_name, package_type, price, amount, bonus, description, sort_order, is_recommended) VALUES
-- 余额充值套餐
('新手体验', 'BALANCE', 100.00, 100.00, 0.00, '适合初次体验的用户', 1, 0),
('月度套餐', 'BALANCE', 300.00, 300.00, 30.00, '月度优惠充值，送30元', 2, 1),
('季度优惠', 'BALANCE', 999.00, 999.00, 201.00, '季度大额优惠，送201元', 3, 1),
('年度VIP', 'BALANCE', 1999.00, 1999.00, 501.00, '年度超值套餐，送501元', 4, 0);

INSERT INTO packages (package_name, package_type, package_category, price, card_count, validity_days, description, features, sort_order, is_recommended) VALUES
-- 次卡套餐
('10次体验卡', 'MEMBER_CARD', 'TIMES', 200.00, 10, 60, '10次健身体验，适合初学者', '["免费体测", "器械使用指导"]', 5, 0),
('30次标准卡', 'MEMBER_CARD', 'TIMES', 540.00, 30, 90, '30次健身训练，灵活使用', '["免费体测", "器械使用指导", "淋浴服务"]', 6, 1),
('50次优惠卡', 'MEMBER_CARD', 'TIMES', 850.00, 50, 120, '50次健身训练，更优惠的价格', '["免费体测", "器械使用指导", "淋浴服务", "储物柜使用"]', 7, 1),
('100次超值卡', 'MEMBER_CARD', 'TIMES', 1500.00, 100, 180, '100次健身训练，超值优惠', '["免费体测", "器械使用指导", "淋浴服务", "储物柜使用", "毛巾服务"]', 8, 0);

INSERT INTO packages (package_name, package_type, package_category, price, validity_days, description, features, sort_order, is_recommended) VALUES
-- 周卡套餐
('单周体验卡', 'MEMBER_CARD', 'WEEKLY', 88.00, 7, '7天无限次健身体验', '["无限次健身", "器械使用指导"]', 9, 0),
('双周畅练卡', 'MEMBER_CARD', 'WEEKLY', 158.00, 14, '14天无限次健身训练', '["无限次健身", "器械使用指导", "淋浴服务"]', 10, 0),

-- 月卡套餐
('月度标准卡', 'MEMBER_CARD', 'MONTHLY', 288.00, 30, '30天无限次健身训练', '["无限次健身", "器械使用指导", "淋浴服务", "储物柜使用"]', 11, 1),
('季度优惠卡', 'MEMBER_CARD', 'MONTHLY', 768.00, 90, '90天无限次健身训练，季度优惠', '["无限次健身", "器械使用指导", "淋浴服务", "储物柜使用", "毛巾服务"]', 12, 1),
('半年畅练卡', 'MEMBER_CARD', 'MONTHLY', 1380.00, 180, '180天无限次健身训练，半年优惠', '["无限次健身", "器械使用指导", "淋浴服务", "储物柜使用", "毛巾服务", "免费停车"]', 13, 0),

-- 年卡套餐
('年度标准卡', 'MEMBER_CARD', 'YEARLY', 2388.00, 365, '365天无限次健身训练', '["无限次健身", "器械使用指导", "淋浴服务", "储物柜使用", "毛巾服务", "免费停车", "生日特权"]', 14, 1),
('年度VIP卡', 'MEMBER_CARD', 'YEARLY', 3888.00, 365, '365天VIP健身服务，尊享特权', '["无限次健身", "器械使用指导", "淋浴服务", "储物柜使用", "毛巾服务", "免费停车", "生日特权", "私教体验课", "营养咨询"]', 15, 1),
('终身会员卡', 'MEMBER_CARD', 'YEARLY', 9999.00, 3650, '10年无限次健身服务，终身会员特权', '["无限次健身", "器械使用指导", "淋浴服务", "储物柜使用", "毛巾服务", "免费停车", "生日特权", "私教体验课", "营养咨询", "专属客服", "优先预约"]', 16, 0);

INSERT INTO packages (package_name, package_type, price, course_count, unit_price, course_validity_days, description, sort_order, is_recommended) VALUES
-- 私教课程套餐
('私教体验课', 'TRAINER_COURSE', 180.00, 1, 180.00, 30, '单节私教体验课，适合初次尝试私教服务的会员', 17, 0),
('私教入门套餐', 'TRAINER_COURSE', 720.00, 4, 180.00, 60, '4节私教课程，适合初学者建立基础', 18, 0),
('私教进阶套餐', 'TRAINER_COURSE', 1440.00, 8, 180.00, 90, '8节私教课程，系统性训练计划', 19, 1),
('私教月度套餐', 'TRAINER_COURSE', 2040.00, 12, 170.00, 120, '12节私教课程，月度训练计划，享受优惠价格', 20, 1),
('私教季度套餐', 'TRAINER_COURSE', 3840.00, 24, 160.00, 180, '24节私教课程，季度系统训练，最优惠价格', 21, 1),
('私教年度VIP', 'TRAINER_COURSE', 7200.00, 48, 150.00, 365, '48节私教课程，年度VIP服务，专属教练指导', 22, 0);

-- 插入系统配置数据
INSERT INTO system_config (config_key, config_value, config_type, description, category, is_system) VALUES
('billing.per_minute_rate', '0.50', 'NUMBER', '每分钟计费金额（元）', 'BILLING', 1),
('billing.minimum_charge', '1.00', 'NUMBER', '最低消费金额（元）', 'BILLING', 1),
('billing.free_minutes', '5', 'NUMBER', '免费时长（分钟）', 'BILLING', 1),
('member_card.default_validity_days', '365', 'NUMBER', '会员卡默认有效期（天）', 'MEMBER_CARD', 0),
('trainer_course.default_validity_days', '90', 'NUMBER', '私教课程默认有效期（天）', 'TRAINER_COURSE', 0),
('system.gym_name', 'BlackPink铁馆', 'STRING', '健身房名称', 'GENERAL', 0),
('system.contact_phone', '18910477653', 'STRING', '联系电话', 'GENERAL', 0),
('notification.booking_reminder_hours', '2', 'NUMBER', '预约提醒提前小时数', 'NOTIFICATION', 0); 