-- 人脸识别功能相关数据库表

-- 人脸信息表
CREATE TABLE IF NOT EXISTS `face_info` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `member_id` bigint(20) NOT NULL COMMENT '会员ID',
  `face_features` longtext NOT NULL COMMENT '人脸特征数据（Base64编码）',
  `face_image_path` varchar(500) DEFAULT NULL COMMENT '人脸图片路径',
  `confidence_threshold` double DEFAULT 0.8 COMMENT '人脸识别置信度阈值',
  `status` tinyint(4) DEFAULT 1 COMMENT '状态：1-启用，0-禁用',
  `last_recognition_time` datetime DEFAULT NULL COMMENT '最后识别时间',
  `recognition_count` int(11) DEFAULT 0 COMMENT '识别次数',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(4) DEFAULT 0 COMMENT '是否删除：1-已删除，0-未删除',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_member_id` (`member_id`),
  KEY `idx_status` (`status`),
  KEY `idx_deleted` (`deleted`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='人脸信息表';

-- 签到记录表
CREATE TABLE IF NOT EXISTS `checkin_record` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `member_id` bigint(20) NOT NULL COMMENT '会员ID',
  `member_no` varchar(50) NOT NULL COMMENT '会员编号',
  `member_name` varchar(100) NOT NULL COMMENT '会员姓名',
  `checkin_type` varchar(20) NOT NULL COMMENT '签到类型：FACE-刷脸签到，NORMAL-普通签到，CARD-刷卡签到',
  `checkin_time` datetime NOT NULL COMMENT '签到时间',
  `status` tinyint(4) DEFAULT 1 COMMENT '签到状态：1-成功，0-失败',
  `face_confidence` double DEFAULT NULL COMMENT '人脸识别置信度（刷脸签到时使用）',
  `device_info` varchar(200) DEFAULT NULL COMMENT '签到设备信息',
  `ip_address` varchar(50) DEFAULT NULL COMMENT '签到IP地址',
  `location` varchar(200) DEFAULT NULL COMMENT '签到地点',
  `failure_reason` varchar(500) DEFAULT NULL COMMENT '失败原因（签到失败时记录）',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(4) DEFAULT 0 COMMENT '是否删除：1-已删除，0-未删除',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`),
  KEY `idx_member_id` (`member_id`),
  KEY `idx_member_no` (`member_no`),
  KEY `idx_checkin_time` (`checkin_time`),
  KEY `idx_checkin_type` (`checkin_type`),
  KEY `idx_status` (`status`),
  KEY `idx_deleted` (`deleted`),
  KEY `idx_date_member` (`checkin_time`, `member_id`),
  CONSTRAINT `fk_checkin_member` FOREIGN KEY (`member_id`) REFERENCES `member` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='签到记录表';

-- 插入示例数据（可选）
-- INSERT INTO `face_info` (`member_id`, `face_features`, `confidence_threshold`, `status`, `recognition_count`, `remark`) 
-- VALUES (1, 'sample_face_features_base64_encoded_string', 0.8, 1, 0, '示例人脸数据');

-- INSERT INTO `checkin_record` (`member_id`, `member_no`, `member_name`, `checkin_type`, `checkin_time`, `status`, `device_info`, `location`, `remark`) 
-- VALUES (1, 'M001', '张三', 'FACE', NOW(), 1, '小程序', '健身房', '刷脸签到示例');

-- 创建视图：今日签到统计
CREATE OR REPLACE VIEW `v_today_checkin_stats` AS
SELECT 
    COUNT(*) as total_checkins,
    SUM(CASE WHEN checkin_type = 'FACE' THEN 1 ELSE 0 END) as face_checkins,
    SUM(CASE WHEN checkin_type = 'NORMAL' THEN 1 ELSE 0 END) as normal_checkins,
    SUM(CASE WHEN checkin_type = 'CARD' THEN 1 ELSE 0 END) as card_checkins
FROM checkin_record 
WHERE DATE(checkin_time) = CURDATE() 
  AND status = 1 
  AND deleted = 0;

-- 创建视图：会员签到统计
CREATE OR REPLACE VIEW `v_member_checkin_stats` AS
SELECT 
    m.id as member_id,
    m.member_no,
    m.name as member_name,
    COUNT(cr.id) as total_checkins,
    MAX(cr.checkin_time) as last_checkin_time,
    SUM(CASE WHEN cr.checkin_type = 'FACE' THEN 1 ELSE 0 END) as face_checkins,
    SUM(CASE WHEN cr.checkin_type = 'NORMAL' THEN 1 ELSE 0 END) as normal_checkins,
    SUM(CASE WHEN DATE(cr.checkin_time) = CURDATE() THEN 1 ELSE 0 END) as today_checkins
FROM member m
LEFT JOIN checkin_record cr ON m.id = cr.member_id AND cr.status = 1 AND cr.deleted = 0
WHERE m.deleted = 0
GROUP BY m.id, m.member_no, m.name;

-- 创建索引优化查询性能
CREATE INDEX idx_checkin_record_date ON checkin_record(DATE(checkin_time));
CREATE INDEX idx_checkin_record_member_date ON checkin_record(member_id, DATE(checkin_time));

-- 创建存储过程：清理过期的人脸图片记录
DELIMITER $$
CREATE PROCEDURE CleanupExpiredFaceRecords()
BEGIN
    DECLARE done INT DEFAULT FALSE;
    DECLARE face_path VARCHAR(500);
    DECLARE face_cursor CURSOR FOR 
        SELECT face_image_path 
        FROM face_info 
        WHERE deleted = 1 
          AND update_time < DATE_SUB(NOW(), INTERVAL 30 DAY);
    DECLARE CONTINUE HANDLER FOR NOT FOUND SET done = TRUE;
    
    OPEN face_cursor;
    read_loop: LOOP
        FETCH face_cursor INTO face_path;
        IF done THEN
            LEAVE read_loop;
        END IF;
        
        -- 这里可以添加删除物理文件的逻辑
        -- 实际项目中可能需要通过应用程序来处理文件删除
        
    END LOOP;
    CLOSE face_cursor;
    
    -- 删除30天前的软删除记录
    DELETE FROM face_info 
    WHERE deleted = 1 
      AND update_time < DATE_SUB(NOW(), INTERVAL 30 DAY);
      
    -- 删除90天前的签到记录
    DELETE FROM checkin_record 
    WHERE deleted = 1 
      AND update_time < DATE_SUB(NOW(), INTERVAL 90 DAY);
      
END$$
DELIMITER ;

-- 创建定时任务（需要管理员权限）
-- 每天凌晨2点执行清理任务
-- CREATE EVENT IF NOT EXISTS cleanup_face_records
-- ON SCHEDULE EVERY 1 DAY STARTS '2024-01-01 02:00:00'
-- DO CALL CleanupExpiredFaceRecords(); 