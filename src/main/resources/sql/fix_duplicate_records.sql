-- 修复MQTT消息重复消费导致的重复记录问题
-- 1. 清理重复记录
-- 2. 添加唯一性约束防止未来重复插入

USE blackpink_gym;

-- 备份原表数据
CREATE TABLE member_entry_exit_records_backup_20250729 AS 
SELECT * FROM member_entry_exit_records;

-- 先临时禁用strict mode以便GROUP BY操作
SET SESSION sql_mode = 'NO_ENGINE_SUBSTITUTION';

-- 创建临时表存储去重后的数据
CREATE TEMPORARY TABLE temp_unique_records AS
SELECT 
    MIN(id) as id,  -- 保留最小ID的记录
    member_no,
    ANY_VALUE(member_name) as member_name,
    ANY_VALUE(device_id) as device_id,
    ANY_VALUE(device_name) as device_name,
    device_serial_number,
    ANY_VALUE(device_ip) as device_ip,
    record_type,
    identify_type,
    ANY_VALUE(identify_result) as identify_result,
    ANY_VALUE(pass_time_type) as pass_time_type,
    ANY_VALUE(permission_time_type) as permission_time_type,
    ANY_VALUE(alive_type) as alive_type,
    ANY_VALUE(mask_state) as mask_state,
    ANY_VALUE(temperature) as temperature,
    ANY_VALUE(photo_path) as photo_path,
    record_time,
    ANY_VALUE(callback_data) as callback_data,
    ANY_VALUE(duration_minutes) as duration_minutes,
    ANY_VALUE(billing_amount) as billing_amount,
    ANY_VALUE(billing_type) as billing_type,
    ANY_VALUE(processed) as processed,
    MIN(create_time) as create_time,
    MAX(update_time) as update_time,
    ANY_VALUE(remark) as remark
FROM member_entry_exit_records
GROUP BY 
    member_no, 
    device_serial_number, 
    DATE_FORMAT(record_time, '%Y-%m-%d %H:%i:%s'), -- 按秒级时间分组
    record_type,
    identify_type;

-- 恢复strict mode
SET SESSION sql_mode = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION';

-- 显示清理前后的统计信息
SELECT 
    '清理前' as status,
    COUNT(*) as total_records,
    COUNT(DISTINCT CONCAT(member_no, device_serial_number, record_time)) as unique_records
FROM member_entry_exit_records
UNION ALL
SELECT 
    '清理后' as status,
    COUNT(*) as total_records,
    COUNT(*) as unique_records
FROM temp_unique_records;

-- 清空原表
DELETE FROM member_entry_exit_records;

-- 插入去重后的数据
INSERT INTO member_entry_exit_records (
    id, member_no, member_name, device_id, device_name, device_serial_number, device_ip,
    record_type, identify_type, identify_result, pass_time_type, permission_time_type,
    alive_type, mask_state, temperature, photo_path, record_time, callback_data,
    duration_minutes, billing_amount, billing_type, processed, create_time, update_time, remark
)
SELECT 
    id, member_no, member_name, device_id, device_name, device_serial_number, device_ip,
    record_type, identify_type, identify_result, pass_time_type, permission_time_type,
    alive_type, mask_state, temperature, photo_path, record_time, callback_data,
    duration_minutes, billing_amount, billing_type, processed, create_time, update_time, remark
FROM temp_unique_records;

-- 重置自增ID
ALTER TABLE member_entry_exit_records AUTO_INCREMENT = 1;

-- 添加唯一性约束防止重复插入
-- 基于会员编号、设备序列号、记录时间（精确到秒）和记录类型的组合唯一性
ALTER TABLE member_entry_exit_records 
ADD CONSTRAINT uk_member_device_time_type 
UNIQUE KEY (member_no, device_serial_number, record_time, record_type);

-- 创建索引提升查询性能
CREATE INDEX idx_member_no_record_time ON member_entry_exit_records(member_no, record_time);
CREATE INDEX idx_device_serial_record_time ON member_entry_exit_records(device_serial_number, record_time);
CREATE INDEX idx_record_time ON member_entry_exit_records(record_time);

-- 显示最终结果
SELECT 
    '最终结果' as status,
    COUNT(*) as total_records,
    COUNT(DISTINCT CONCAT(member_no, device_serial_number, record_time)) as unique_records
FROM member_entry_exit_records;

-- 显示约束信息
SHOW INDEX FROM member_entry_exit_records WHERE Key_name = 'uk_member_device_time_type';

-- 清理临时表
DROP TEMPORARY TABLE temp_unique_records; 