-- 会员表结构更新SQL
-- 更新现有member表结构，确保字段命名一致

-- 检查并更新表结构
USE blackpink_gym;

-- 如果member表不存在，创建新表
CREATE TABLE IF NOT EXISTS `member` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '会员ID',
  `member_number` varchar(20) NOT NULL COMMENT '会员编号',
  `name` varchar(50) NOT NULL COMMENT '姓名',
  `phone` varchar(11) NOT NULL COMMENT '手机号',
  `gender` tinyint DEFAULT '0' COMMENT '性别：0-未知，1-男，2-女',
  `age` int DEFAULT NULL COMMENT '年龄',
  `id_card` varchar(18) DEFAULT NULL COMMENT '身份证号',
  `emergency_contact` varchar(50) DEFAULT NULL COMMENT '紧急联系人',
  `emergency_phone` varchar(11) DEFAULT NULL COMMENT '紧急联系电话',
  `address` text COMMENT '地址',
  `membership_type` varchar(20) DEFAULT 'MINUTE' COMMENT '会员类型：MINUTE-按分钟，WEEK-周卡，MONTH-月卡，YEAR-年卡',
  `remaining_minutes` int DEFAULT '0' COMMENT '剩余分钟数（按分钟计费时使用）',
  `balance` decimal(10,2) DEFAULT '0.00' COMMENT '账户余额',
  `total_recharge` decimal(10,2) DEFAULT '0.00' COMMENT '总充值金额',
  `status` tinyint DEFAULT '1' COMMENT '状态：0-冻结，1-正常',
  `expiry_date` datetime DEFAULT NULL COMMENT '过期时间',
  `last_checkin_time` datetime DEFAULT NULL COMMENT '最后签到时间',
  `checkin_count` int DEFAULT '0' COMMENT '签到次数',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint DEFAULT '0' COMMENT '删除标记：0-未删除，1-已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_member_number` (`member_number`),
  UNIQUE KEY `uk_phone` (`phone`),
  KEY `idx_name` (`name`),
  KEY `idx_membership_type` (`membership_type`),
  KEY `idx_status` (`status`),
  KEY `idx_expiry_date` (`expiry_date`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='会员信息表';

-- 插入测试数据（如果不存在）
INSERT IGNORE INTO `member` (
  `member_number`, `name`, `phone`, `gender`, `age`, `id_card`, 
  `emergency_contact`, `emergency_phone`, `address`, `membership_type`, 
  `remaining_minutes`, `balance`, `total_recharge`, `status`, 
  `expiry_date`, `checkin_count`
) VALUES
('BP20240101001', 'BlackPink-Jennie', '13800138001', 2, 28, '320101199601151234', 
 'Jennie Mom', '13900139001', '韩国首尔江南区', 'YEAR', 0, 0.00, 2999.00, 1, 
 '2024-12-31 23:59:59', 156),
 
('BP20240101002', 'BlackPink-Lisa', '13800138002', 2, 27, '320101199703271234', 
 'Lisa Mom', '13900139002', '泰国曼谷', 'MONTH', 0, 0.00, 299.00, 1, 
 '2024-03-31 23:59:59', 28),
 
('BP20240101003', 'BlackPink-Rosé', '13800138003', 2, 27, '320101199702111234', 
 'Rosé Dad', '13900139003', '澳大利亚墨尔本', 'MINUTE', 1200, 50.00, 650.00, 1, 
 NULL, 89),
 
('BP20240101004', 'BlackPink-Jisoo', '13800138004', 2, 29, '320101199501031234', 
 'Jisoo Sister', '13900139004', '韩国首尔弘大', 'WEEK', 0, 0.00, 99.00, 0, 
 '2024-01-31 23:59:59', 12),
 
('BP20240101005', '健身达人王小明', '13800138005', 1, 25, '320101199901151234', 
 '王妈妈', '13900139005', '江苏省南京市', 'MONTH', 0, 0.00, 299.00, 1, 
 '2024-04-30 23:59:59', 45),
 
('BP20240101006', '瑜伽女神李小美', '13800138006', 2, 23, '320101200101011234', 
 '李爸爸', '13900139006', '上海市浦东新区', 'YEAR', 0, 100.00, 2999.00, 1, 
 '2024-12-31 23:59:59', 203),
 
('BP20240101007', '肌肉男张大力', '13800138007', 1, 30, '320101199401151234', 
 '张老婆', '13900139007', '北京市朝阳区', 'MINUTE', 800, 20.00, 400.00, 1, 
 NULL, 67),
 
('BP20240101008', '跑步爱好者赵小跑', '13800138008', 2, 26, '320101199802151234', 
 '赵妈妈', '13900139008', '广州市天河区', 'WEEK', 0, 0.00, 198.00, 1, 
 '2024-02-15 23:59:59', 23);

-- 创建会员编号序列表（用于生成唯一编号）
CREATE TABLE IF NOT EXISTS `member_sequence` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `date_key` varchar(8) NOT NULL COMMENT '日期键（YYYYMMDD）',
  `sequence_no` int DEFAULT '0' COMMENT '当日序列号',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_date_key` (`date_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='会员编号序列表'; 