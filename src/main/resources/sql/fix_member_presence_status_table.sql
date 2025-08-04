-- 修复t_member_presence_status表结构
-- 添加缺失的字段以保持代码兼容性

USE blackpink_gym;

-- 添加is_present字段
ALTER TABLE t_member_presence_status 
ADD COLUMN is_present TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否在场：0-不在场，1-在场' 
AFTER member_name;

-- 添加session_count字段
ALTER TABLE t_member_presence_status 
ADD COLUMN session_count INT DEFAULT 0 COMMENT '进出场次数' 
AFTER total_duration_minutes;

-- 添加entry_time字段
ALTER TABLE t_member_presence_status 
ADD COLUMN entry_time TIMESTAMP NULL COMMENT '最近进场时间' 
AFTER session_count;

-- 添加entry_device_id字段
ALTER TABLE t_member_presence_status 
ADD COLUMN entry_device_id BIGINT NULL COMMENT '进场设备ID' 
AFTER entry_time;

-- 添加entry_device_name字段
ALTER TABLE t_member_presence_status 
ADD COLUMN entry_device_name VARCHAR(100) NULL COMMENT '进场设备名称' 
AFTER entry_device_id;

-- 添加exit_time字段
ALTER TABLE t_member_presence_status 
ADD COLUMN exit_time TIMESTAMP NULL COMMENT '最近出场时间' 
AFTER entry_device_name;

-- 添加exit_device_id字段
ALTER TABLE t_member_presence_status 
ADD COLUMN exit_device_id BIGINT NULL COMMENT '出场设备ID' 
AFTER exit_time;

-- 添加exit_device_name字段
ALTER TABLE t_member_presence_status 
ADD COLUMN exit_device_name VARCHAR(100) NULL COMMENT '出场设备名称' 
AFTER exit_device_id;

-- 创建触发器，同步current_status和is_present字段
DELIMITER $$

-- 插入时同步字段
DROP TRIGGER IF EXISTS sync_presence_status_insert$$
CREATE TRIGGER sync_presence_status_insert 
BEFORE INSERT ON t_member_presence_status 
FOR EACH ROW 
BEGIN
    IF NEW.current_status = 'IN' THEN
        SET NEW.is_present = 1;
    ELSE
        SET NEW.is_present = 0;
    END IF;
END$$

-- 更新时同步字段
DROP TRIGGER IF EXISTS sync_presence_status_update$$
CREATE TRIGGER sync_presence_status_update 
BEFORE UPDATE ON t_member_presence_status 
FOR EACH ROW 
BEGIN
    IF NEW.current_status = 'IN' THEN
        SET NEW.is_present = 1;
    ELSE
        SET NEW.is_present = 0;
    END IF;
END$$

DELIMITER ;

-- 同步现有数据
UPDATE t_member_presence_status 
SET is_present = CASE 
    WHEN current_status = 'IN' THEN 1 
    ELSE 0 
END;

-- 添加索引
CREATE INDEX idx_is_present ON t_member_presence_status(is_present);
CREATE INDEX idx_entry_time ON t_member_presence_status(entry_time);
CREATE INDEX idx_exit_time ON t_member_presence_status(exit_time);

SELECT 'Member presence status table structure fixed successfully!' as message; 