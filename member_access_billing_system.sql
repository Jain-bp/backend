-- 会员进出场记录和计费系统数据库表

-- 1. 会员当前状态表（用于跟踪会员是否在场）
CREATE TABLE t_member_presence_status (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    member_id BIGINT NOT NULL COMMENT '会员ID',
    member_no VARCHAR(50) NOT NULL COMMENT '会员编号',
    member_name VARCHAR(100) COMMENT '会员姓名',
    current_status ENUM('IN', 'OUT') NOT NULL DEFAULT 'OUT' COMMENT '当前状态：IN-在场，OUT-不在场',
    last_entry_device_id BIGINT COMMENT '最后进场设备ID',
    last_entry_device_name VARCHAR(100) COMMENT '最后进场设备名称',
    last_entry_time TIMESTAMP COMMENT '最后进场时间',
    last_exit_device_id BIGINT COMMENT '最后出场设备ID',
    last_exit_device_name VARCHAR(100) COMMENT '最后出场设备名称',
    last_exit_time TIMESTAMP COMMENT '最后出场时间',
    total_duration_minutes INT DEFAULT 0 COMMENT '总在场时长（分钟）',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_member_id (member_id),
    UNIQUE KEY uk_member_no (member_no),
    INDEX idx_current_status (current_status),
    INDEX idx_update_time (update_time)
) COMMENT='会员当前状态表';

-- 2. 会员进出场详细记录表
CREATE TABLE t_member_access_detail (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    member_id BIGINT NOT NULL COMMENT '会员ID',
    member_no VARCHAR(50) NOT NULL COMMENT '会员编号',
    member_name VARCHAR(100) COMMENT '会员姓名',
    device_id BIGINT NOT NULL COMMENT '设备ID',
    device_name VARCHAR(100) COMMENT '设备名称',
    device_serial_number VARCHAR(100) COMMENT '设备序列号',
    device_ip VARCHAR(50) COMMENT '设备IP地址',
    access_type ENUM('ENTRY', 'EXIT') NOT NULL COMMENT '进出类型：ENTRY-进场，EXIT-出场',
    identify_type VARCHAR(20) COMMENT '识别方式：face, card, finger等',
    identify_result ENUM('SUCCESS', 'FAILED') NOT NULL COMMENT '识别结果',
    access_time TIMESTAMP NOT NULL COMMENT '进出时间',
    session_id VARCHAR(100) COMMENT '会话ID（同一次进出的唯一标识）',
    duration_minutes INT COMMENT '本次在场时长（分钟，仅EXIT记录有效）',
    member_card_type ENUM('MINUTE', 'TIMES', 'MONTHLY', 'YEARLY', 'TRAINER') COMMENT '会员卡类型',
    member_card_id BIGINT COMMENT '使用的会员卡ID',
    photo_path VARCHAR(500) COMMENT '现场照片路径',
    callback_data JSON COMMENT '完整的回调数据',
    processed TINYINT(1) DEFAULT 0 COMMENT '是否已处理：0-未处理，1-已处理',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_member_id (member_id),
    INDEX idx_member_no (member_no),
    INDEX idx_device_id (device_id),
    INDEX idx_access_type (access_type),
    INDEX idx_access_time (access_time),
    INDEX idx_session_id (session_id),
    INDEX idx_processed (processed)
) COMMENT='会员进出场详细记录表';

-- 3. 会员计费记录表
CREATE TABLE t_member_billing_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    member_id BIGINT NOT NULL COMMENT '会员ID',
    member_no VARCHAR(50) NOT NULL COMMENT '会员编号',
    member_name VARCHAR(100) COMMENT '会员姓名',
    session_id VARCHAR(100) NOT NULL COMMENT '会话ID',
    access_detail_id BIGINT COMMENT '关联的进出场记录ID',
    billing_type ENUM('MINUTE', 'TIMES', 'MONTHLY', 'YEARLY', 'TRAINER', 'FREE') NOT NULL COMMENT '计费类型',
    card_type ENUM('MINUTE', 'TIMES', 'MONTHLY', 'YEARLY', 'TRAINER') COMMENT '使用的卡类型',
    card_id BIGINT COMMENT '使用的卡ID',
    duration_minutes INT NOT NULL DEFAULT 0 COMMENT '计费时长（分钟）',
    rate_per_minute DECIMAL(10,4) DEFAULT 0.4000 COMMENT '每分钟费率（元）',
    billing_amount DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '计费金额',
    balance_before DECIMAL(10,2) COMMENT '扣费前余额',
    balance_after DECIMAL(10,2) COMMENT '扣费后余额',
    times_before INT COMMENT '扣费前次数',
    times_after INT COMMENT '扣费后次数',
    billing_status ENUM('PENDING', 'SUCCESS', 'FAILED', 'INSUFFICIENT_BALANCE', 'INSUFFICIENT_TIMES') NOT NULL DEFAULT 'PENDING' COMMENT '计费状态',
    payment_method ENUM('BALANCE', 'WECHAT_PAY', 'CARD_TIMES', 'CARD_DURATION', 'FREE') COMMENT '支付方式',
    wechat_order_no VARCHAR(100) COMMENT '微信支付订单号',
    billing_time TIMESTAMP NOT NULL COMMENT '计费时间',
    entry_time TIMESTAMP COMMENT '进场时间',
    exit_time TIMESTAMP COMMENT '出场时间',
    remark TEXT COMMENT '备注',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_member_id (member_id),
    INDEX idx_member_no (member_no),
    INDEX idx_session_id (session_id),
    INDEX idx_billing_status (billing_status),
    INDEX idx_billing_time (billing_time),
    INDEX idx_wechat_order_no (wechat_order_no)
) COMMENT='会员计费记录表';

-- 4. 会员卡使用记录表
CREATE TABLE t_member_card_usage (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    member_id BIGINT NOT NULL COMMENT '会员ID',
    member_no VARCHAR(50) NOT NULL COMMENT '会员编号',
    card_id BIGINT NOT NULL COMMENT '会员卡ID',
    card_type ENUM('TIMES', 'MONTHLY', 'YEARLY', 'TRAINER') NOT NULL COMMENT '卡类型',
    usage_type ENUM('ENTRY', 'EXIT', 'DEDUCT') NOT NULL COMMENT '使用类型',
    session_id VARCHAR(100) COMMENT '会话ID',
    access_detail_id BIGINT COMMENT '关联的进出场记录ID',
    times_before INT COMMENT '使用前次数',
    times_after INT COMMENT '使用后次数',
    times_deducted INT DEFAULT 0 COMMENT '扣减次数',
    duration_minutes INT COMMENT '使用时长（分钟）',
    usage_time TIMESTAMP NOT NULL COMMENT '使用时间',
    can_reentry TINYINT(1) DEFAULT 0 COMMENT '是否可重新进入（次卡5分钟内）',
    reentry_deadline TIMESTAMP COMMENT '重新进入截止时间',
    remark TEXT COMMENT '备注',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_member_id (member_id),
    INDEX idx_card_id (card_id),
    INDEX idx_session_id (session_id),
    INDEX idx_usage_time (usage_time),
    INDEX idx_can_reentry (can_reentry)
) COMMENT='会员卡使用记录表';

-- 5. 私教课程使用记录表
CREATE TABLE t_trainer_course_usage (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    member_id BIGINT NOT NULL COMMENT '会员ID',
    member_no VARCHAR(50) NOT NULL COMMENT '会员编号',
    trainer_id BIGINT COMMENT '教练ID',
    course_id BIGINT COMMENT '课程ID',
    appointment_id BIGINT COMMENT '预约ID',
    session_id VARCHAR(100) COMMENT '会话ID',
    access_detail_id BIGINT COMMENT '关联的进出场记录ID',
    course_name VARCHAR(200) COMMENT '课程名称',
    scheduled_start_time TIMESTAMP COMMENT '预约开始时间',
    scheduled_end_time TIMESTAMP COMMENT '预约结束时间',
    actual_start_time TIMESTAMP COMMENT '实际开始时间',
    actual_end_time TIMESTAMP COMMENT '实际结束时间',
    duration_minutes INT COMMENT '实际时长（分钟）',
    course_status ENUM('SCHEDULED', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED') DEFAULT 'SCHEDULED' COMMENT '课程状态',
    deduct_status ENUM('NOT_DEDUCTED', 'DEDUCTED', 'REFUNDED') DEFAULT 'NOT_DEDUCTED' COMMENT '扣减状态',
    remark TEXT COMMENT '备注',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_member_id (member_id),
    INDEX idx_trainer_id (trainer_id),
    INDEX idx_appointment_id (appointment_id),
    INDEX idx_session_id (session_id),
    INDEX idx_scheduled_start_time (scheduled_start_time),
    INDEX idx_course_status (course_status)
) COMMENT='私教课程使用记录表';

-- 6. 微信支付账单表
CREATE TABLE t_wechat_billing (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    member_id BIGINT NOT NULL COMMENT '会员ID',
    member_no VARCHAR(50) NOT NULL COMMENT '会员编号',
    billing_record_id BIGINT NOT NULL COMMENT '关联的计费记录ID',
    order_no VARCHAR(100) NOT NULL COMMENT '订单号',
    wechat_order_no VARCHAR(100) COMMENT '微信订单号',
    amount DECIMAL(10,2) NOT NULL COMMENT '金额',
    duration_minutes INT NOT NULL COMMENT '计费时长（分钟）',
    rate_per_minute DECIMAL(10,4) NOT NULL COMMENT '每分钟费率',
    payment_status ENUM('PENDING', 'PAID', 'FAILED', 'CANCELLED', 'REFUNDED') NOT NULL DEFAULT 'PENDING' COMMENT '支付状态',
    payment_time TIMESTAMP COMMENT '支付时间',
    notify_time TIMESTAMP COMMENT '通知时间',
    trade_no VARCHAR(100) COMMENT '交易流水号',
    payment_method VARCHAR(50) COMMENT '支付方式',
    remark TEXT COMMENT '备注',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_order_no (order_no),
    INDEX idx_member_id (member_id),
    INDEX idx_billing_record_id (billing_record_id),
    INDEX idx_wechat_order_no (wechat_order_no),
    INDEX idx_payment_status (payment_status),
    INDEX idx_create_time (create_time)
) COMMENT='微信支付账单表';

-- 7. 系统计费配置表
CREATE TABLE t_billing_config (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    config_key VARCHAR(100) NOT NULL COMMENT '配置键',
    config_value VARCHAR(500) NOT NULL COMMENT '配置值',
    config_type ENUM('STRING', 'NUMBER', 'BOOLEAN', 'JSON') NOT NULL DEFAULT 'STRING' COMMENT '配置类型',
    description TEXT COMMENT '配置描述',
    is_active TINYINT(1) DEFAULT 1 COMMENT '是否启用',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_config_key (config_key),
    INDEX idx_is_active (is_active)
) COMMENT='系统计费配置表';

-- 插入默认计费配置
INSERT INTO t_billing_config (config_key, config_value, config_type, description) VALUES
('minute_billing_rate', '0.4000', 'NUMBER', '计时卡每分钟费率（元）'),
('times_card_reentry_minutes', '5', 'NUMBER', '次卡出场后可重新进入的时间（分钟）'),
('billing_async_enabled', 'true', 'BOOLEAN', '是否启用异步计费'),
('wechat_pay_enabled', 'true', 'BOOLEAN', '是否启用微信支付'),
('auto_billing_enabled', 'true', 'BOOLEAN', '是否启用自动计费'),
('billing_precision', '2', 'NUMBER', '计费精度（小数位数）'),
('min_billing_amount', '0.01', 'NUMBER', '最小计费金额（元）'),
('max_session_hours', '24', 'NUMBER', '最大会话时长（小时）'); 