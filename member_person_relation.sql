-- 会员与设备人员关联表
CREATE TABLE `member_person_relation` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `member_id` BIGINT(20) NOT NULL COMMENT '会员ID',
    `device_person_id` BIGINT(20) NOT NULL COMMENT '设备人员ID',
    `device_id` BIGINT(20) COMMENT '设备ID',
    `relation_type` TINYINT(4) NOT NULL DEFAULT 1 COMMENT '关联类型：1-自动关联，2-手动关联',
    `status` TINYINT(4) NOT NULL DEFAULT 1 COMMENT '状态：1-有效，0-无效',
    `sync_status` TINYINT(4) NOT NULL DEFAULT 0 COMMENT '同步状态：0-未同步，1-已同步，2-同步失败',
    `bind_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '绑定时间',
    `unbind_time` DATETIME NULL COMMENT '解绑时间',
    `remark` VARCHAR(255) NULL COMMENT '备注',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_member_device_person` (`member_id`, `device_person_id`),
    KEY `idx_member_id` (`member_id`),
    KEY `idx_device_person_id` (`device_person_id`),
    KEY `idx_device_id` (`device_id`),
    KEY `idx_status` (`status`),
    KEY `idx_bind_time` (`bind_time`),
    CONSTRAINT `fk_member_person_relation_member` FOREIGN KEY (`member_id`) REFERENCES `member` (`id`) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT `fk_member_person_relation_device_person` FOREIGN KEY (`device_person_id`) REFERENCES `device_person` (`id`) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT `fk_member_person_relation_device` FOREIGN KEY (`device_id`) REFERENCES `access_control_device` (`id`) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='会员与设备人员关联表';

-- 创建关联统计视图
CREATE VIEW `member_person_relation_stats` AS
SELECT 
    mpr.member_id,
    m.name AS member_name,
    m.member_no AS member_number,
    COUNT(mpr.id) AS total_relations,
    COUNT(CASE WHEN mpr.status = 1 THEN 1 END) AS active_relations,
    COUNT(CASE WHEN mpr.sync_status = 1 THEN 1 END) AS synced_relations,
    MIN(mpr.bind_time) AS first_bind_time,
    MAX(mpr.bind_time) AS last_bind_time
FROM member_person_relation mpr
LEFT JOIN member m ON mpr.member_id = m.id
GROUP BY mpr.member_id, m.name, m.member_no;

-- 创建设备人员关联统计视图
CREATE VIEW `device_person_relation_stats` AS
SELECT 
    mpr.device_person_id,
    dp.name AS person_name,
    dp.phone AS person_phone,
    dp.device_person_id AS device_person_code,
    COUNT(mpr.id) AS total_relations,
    COUNT(CASE WHEN mpr.status = 1 THEN 1 END) AS active_relations,
    mpr.member_id,
    m.name AS member_name,
    m.member_no AS member_number,
    mpr.bind_time,
    mpr.sync_status
FROM member_person_relation mpr
LEFT JOIN device_person dp ON mpr.device_person_id = dp.id
LEFT JOIN member m ON mpr.member_id = m.id
WHERE mpr.status = 1;

-- 插入一些示例数据（如果需要）
-- INSERT INTO member_person_relation (member_id, device_person_id, device_id, relation_type, remark) 
-- VALUES (1, 1, 1, 1, '自动关联测试'); 