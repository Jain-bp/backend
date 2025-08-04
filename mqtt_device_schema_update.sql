-- MQTT设备协议支持 - 数据库迁移脚本
-- 为access_control_device表添加MQTT相关字段

-- 添加MQTT服务器地址字段
ALTER TABLE access_control_device ADD COLUMN mqtt_server VARCHAR(255) COMMENT 'MQTT服务器地址';

-- 添加MQTT端口字段
ALTER TABLE access_control_device ADD COLUMN mqtt_port INT DEFAULT 1883 COMMENT 'MQTT端口';

-- 添加MQTT用户名字段
ALTER TABLE access_control_device ADD COLUMN mqtt_username VARCHAR(100) COMMENT 'MQTT用户名';

-- 添加MQTT密码字段
ALTER TABLE access_control_device ADD COLUMN mqtt_password VARCHAR(100) COMMENT 'MQTT密码';

-- 添加MQTT客户端ID字段
ALTER TABLE access_control_device ADD COLUMN mqtt_client_id VARCHAR(100) COMMENT 'MQTT客户端ID';

-- 添加通信协议类型字段
ALTER TABLE access_control_device ADD COLUMN protocol_type VARCHAR(20) DEFAULT 'HTTP' COMMENT '通信协议类型：HTTP/MQTT';

-- 更新现有设备的协议类型为HTTP
UPDATE access_control_device SET protocol_type = 'HTTP' WHERE protocol_type IS NULL;

-- 添加索引以提高查询性能
CREATE INDEX idx_device_protocol_type ON access_control_device(protocol_type);
CREATE INDEX idx_device_mqtt_server ON access_control_device(mqtt_server); 