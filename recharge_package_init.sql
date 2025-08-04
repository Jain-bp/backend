-- 充值套餐表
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
INSERT INTO recharge_package (name, type, platform, price, original_price, duration_value, duration_unit, description, tag, sort_order, is_popular, is_recommended) VALUES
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
INSERT INTO recharge_package (name, type, platform, price, original_price, duration_value, duration_unit, description, tag, sort_order, is_popular, is_recommended) VALUES
('小程序专享周卡', 'WEEKLY', 'MINIPROGRAM', 78.00, 88.00, 7, 'DAY', '小程序用户专享优惠', '专享', 11, TRUE, TRUE),
('小程序专享月卡', 'MONTHLY', 'MINIPROGRAM', 268.00, 298.00, 30, 'DAY', '小程序用户月卡优惠', '专享', 12, FALSE, TRUE);

-- 限时优惠套餐
INSERT INTO recharge_package (name, type, platform, price, original_price, duration_value, duration_unit, description, tag, sort_order, is_popular, is_recommended, start_time, end_time) VALUES
('限时特惠月卡', 'MONTHLY', 'ALL', 199.00, 298.00, 30, 'DAY', '限时特惠，机不可失', '限时', 21, TRUE, TRUE, NOW(), DATE_ADD(NOW(), INTERVAL 30 DAY)); 