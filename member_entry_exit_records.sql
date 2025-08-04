-- 用户进出场记录表
CREATE TABLE member_entry_exit_records (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    member_no VARCHAR(50) NOT NULL COMMENT '会员编号',
    member_name VARCHAR(100) COMMENT '会员姓名',
    device_id BIGINT COMMENT '设备ID',
    device_name VARCHAR(100) COMMENT '设备名称',
    device_serial_number VARCHAR(100) COMMENT '设备序列号',
    device_ip VARCHAR(50) COMMENT '设备IP地址',
    record_type ENUM('ENTRY', 'EXIT') NOT NULL COMMENT '记录类型：ENTRY-进场，EXIT-出场',
    identify_type VARCHAR(20) COMMENT '识别方式：face, card, finger等',
    identify_result ENUM('SUCCESS', 'FAILED', 'STRANGER') NOT NULL COMMENT '识别结果：SUCCESS-成功，FAILED-失败，STRANGER-陌生人',
    pass_time_type ENUM('WITHIN', 'OUTSIDE', 'UNKNOWN') DEFAULT 'UNKNOWN' COMMENT '时间段判断：WITHIN-时间段内，OUTSIDE-时间段外，UNKNOWN-未判断',
    permission_time_type ENUM('VALID', 'INVALID', 'UNKNOWN') DEFAULT 'UNKNOWN' COMMENT '有效期判断：VALID-有效期内，INVALID-有效期外，UNKNOWN-未判断',
    alive_type ENUM('SUCCESS', 'FAILED', 'UNKNOWN') DEFAULT 'UNKNOWN' COMMENT '活体判断：SUCCESS-成功，FAILED-失败，UNKNOWN-未判断',
    mask_state ENUM('WEARING', 'NOT_WEARING', 'UNKNOWN') DEFAULT 'UNKNOWN' COMMENT '口罩状态：WEARING-佩戴，NOT_WEARING-未佩戴，UNKNOWN-未检测',
    temperature DECIMAL(4,1) COMMENT '体温',
    photo_path VARCHAR(500) COMMENT '现场照片路径',
    record_time TIMESTAMP NOT NULL COMMENT '记录时间（设备时间）',
    callback_data JSON COMMENT '完整的回调数据',
    duration_minutes INT COMMENT '在场时长（分钟，仅EXIT记录有效）',
    billing_amount DECIMAL(10,2) DEFAULT 0.00 COMMENT '计费金额',
    billing_type ENUM('MINUTE', 'TIMES', 'MONTH', 'YEAR', 'FREE') COMMENT '计费类型',
    processed TINYINT(1) DEFAULT 0 COMMENT '是否已处理计费：0-未处理，1-已处理',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    remark VARCHAR(500) COMMENT '备注',
    
    INDEX idx_member_no (member_no),
    INDEX idx_device_id (device_id),
    INDEX idx_record_type (record_type),
    INDEX idx_record_time (record_time),
    INDEX idx_identify_result (identify_result),
    INDEX idx_processed (processed),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户进出场记录表';

-- 设备进出方向配置表
CREATE TABLE device_direction_config (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    device_id BIGINT NOT NULL COMMENT '设备ID',
    device_name VARCHAR(100) COMMENT '设备名称',
    direction ENUM('ENTRY', 'EXIT', 'BOTH') NOT NULL DEFAULT 'BOTH' COMMENT '设备方向：ENTRY-仅进场，EXIT-仅出场，BOTH-进出场',
    location VARCHAR(200) COMMENT '设备位置描述',
    priority INT DEFAULT 0 COMMENT '优先级（数字越大优先级越高）',
    enabled TINYINT(1) DEFAULT 1 COMMENT '是否启用：0-禁用，1-启用',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    
    UNIQUE KEY uk_device_id (device_id),
    INDEX idx_direction (direction),
    INDEX idx_enabled (enabled)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='设备进出方向配置表';

-- 插入默认的设备方向配置（假设设备ID为5是主门闸机）
INSERT INTO device_direction_config (device_id, device_name, direction, location, priority, enabled) 
VALUES (5, '主门闸机', 'BOTH', '健身房主入口', 1, 1)
ON DUPLICATE KEY UPDATE 
    device_name = VALUES(device_name),
    direction = VALUES(direction),
    location = VALUES(location),
    priority = VALUES(priority),
    enabled = VALUES(enabled);

-- 会员在场状态表（用于跟踪用户当前是否在场）
CREATE TABLE member_presence_status (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    member_no VARCHAR(50) NOT NULL COMMENT '会员编号',
    member_name VARCHAR(100) COMMENT '会员姓名',
    is_present TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否在场：0-不在场，1-在场',
    entry_time TIMESTAMP COMMENT '最近进场时间',
    entry_device_id BIGINT COMMENT '进场设备ID',
    entry_device_name VARCHAR(100) COMMENT '进场设备名称',
    exit_time TIMESTAMP COMMENT '最近出场时间',
    exit_device_id BIGINT COMMENT '出场设备ID',
    exit_device_name VARCHAR(100) COMMENT '出场设备名称',
    total_duration_minutes INT DEFAULT 0 COMMENT '总在场时长（分钟）',
    session_count INT DEFAULT 0 COMMENT '进出场次数',
    last_update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后更新时间',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    
    UNIQUE KEY uk_member_no (member_no),
    INDEX idx_is_present (is_present),
    INDEX idx_entry_time (entry_time),
    INDEX idx_exit_time (exit_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='会员在场状态表'; 