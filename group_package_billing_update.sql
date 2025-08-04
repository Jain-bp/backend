-- 团包计费系统数据库更新脚本

-- 1. 为计费记录表添加团包相关字段
ALTER TABLE t_member_billing_record 
ADD COLUMN group_package_id BIGINT COMMENT '团包ID',
ADD COLUMN group_package_name VARCHAR(100) COMMENT '团包名称',
ADD COLUMN times_deducted INT DEFAULT 0 COMMENT '扣减次数（团包次卡）',
ADD COLUMN minutes_deducted INT DEFAULT 0 COMMENT '扣减时长（团包计时）';

-- 2. 更新计费类型枚举，添加团包类型
-- 注意：这个需要根据实际使用的数据库类型来调整
-- MySQL 8.0+ 支持 ALTER TABLE ... MODIFY COLUMN 来修改枚举
-- 这里提供示例，实际使用时可能需要重建表或使用其他方法

-- 3. 创建团包使用记录表（如果不存在）
CREATE TABLE IF NOT EXISTS t_group_package_usage_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    member_group_package_id BIGINT NOT NULL COMMENT '会员团包ID',
    member_id BIGINT NOT NULL COMMENT '会员ID',
    member_no VARCHAR(50) NOT NULL COMMENT '会员编号',
    session_id VARCHAR(100) COMMENT '会话ID',
    access_detail_id BIGINT COMMENT '关联的进出场记录ID',
    usage_type ENUM('COUNT', 'MINUTES') NOT NULL COMMENT '使用类型：COUNT-次数，MINUTES-时长',
    usage_value INT NOT NULL COMMENT '使用数量',
    usage_time TIMESTAMP NOT NULL COMMENT '使用时间',
    description VARCHAR(500) COMMENT '使用描述',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_member_group_package (member_group_package_id),
    INDEX idx_member_usage_time (member_id, usage_time),
    INDEX idx_session_id (session_id)
) COMMENT '团包使用记录表';

-- 4. 更新系统配置表，添加团包相关配置
INSERT INTO t_billing_config (config_key, config_value, config_type, description, is_active) VALUES
('group_package_priority_enabled', 'true', 'BOOLEAN', '是否启用团包优先计费', 1),
('group_package_fallback_to_minute', 'true', 'BOOLEAN', '团包不足时是否回退到计时计费', 1),
('group_package_auto_deduct', 'true', 'BOOLEAN', '是否自动扣减团包', 1)
ON DUPLICATE KEY UPDATE 
config_value = VALUES(config_value),
description = VALUES(description),
is_active = VALUES(is_active);

-- 5. 创建团包计费统计视图
CREATE OR REPLACE VIEW v_group_package_billing_stats AS
SELECT 
    mgp.id as member_group_package_id,
    mgp.package_name,
    mgp.package_type,
    mgp.total_count,
    mgp.used_count,
    mgp.total_minutes,
    mgp.used_minutes,
    mgp.max_members,
    mgp.current_members,
    mgp.expire_date,
    COUNT(mbr.id) as billing_records_count,
    SUM(CASE WHEN mbr.billing_status = 'SUCCESS' THEN 1 ELSE 0 END) as successful_billings,
    SUM(mbr.times_deducted) as total_times_deducted,
    SUM(mbr.minutes_deducted) as total_minutes_deducted,
    MAX(mbr.billing_time) as last_billing_time
FROM t_member_group_package mgp
LEFT JOIN t_member_billing_record mbr ON mgp.id = mbr.group_package_id
GROUP BY mgp.id, mgp.package_name, mgp.package_type, mgp.total_count, mgp.used_count, 
         mgp.total_minutes, mgp.used_minutes, mgp.max_members, mgp.current_members, mgp.expire_date;

-- 6. 添加索引优化查询性能
ALTER TABLE t_member_billing_record 
ADD INDEX idx_group_package_billing (group_package_id, billing_time),
ADD INDEX idx_member_billing_type (member_id, billing_type, billing_time);

-- 7. 创建团包计费日志表
CREATE TABLE IF NOT EXISTS t_group_package_billing_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    member_group_package_id BIGINT NOT NULL COMMENT '会员团包ID',
    member_id BIGINT NOT NULL COMMENT '会员ID',
    member_no VARCHAR(50) NOT NULL COMMENT '会员编号',
    operation_type ENUM('DEDUCT_COUNT', 'DEDUCT_MINUTES', 'FALLBACK_TO_MINUTE', 'INSUFFICIENT') NOT NULL COMMENT '操作类型',
    before_count INT COMMENT '操作前次数',
    after_count INT COMMENT '操作后次数',
    before_minutes INT COMMENT '操作前时长',
    after_minutes INT COMMENT '操作后时长',
    deduct_value INT COMMENT '扣减数量',
    session_id VARCHAR(100) COMMENT '会话ID',
    billing_record_id BIGINT COMMENT '关联的计费记录ID',
    operation_result ENUM('SUCCESS', 'FAILED', 'INSUFFICIENT') NOT NULL COMMENT '操作结果',
    error_message TEXT COMMENT '错误信息',
    operation_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    INDEX idx_member_package_time (member_id, member_group_package_id, operation_time),
    INDEX idx_session_operation (session_id, operation_type),
    INDEX idx_billing_record (billing_record_id)
) COMMENT '团包计费操作日志表'; 