-- BlackPink 24H健身房管理系统数据库初始化脚本

-- 创建数据库
CREATE DATABASE IF NOT EXISTS blackpink_gym DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE blackpink_gym;

-- 管理员表
CREATE TABLE IF NOT EXISTS sys_admin (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码',
    real_name VARCHAR(50) NOT NULL COMMENT '真实姓名',
    email VARCHAR(100) COMMENT '邮箱',
    phone VARCHAR(20) COMMENT '手机号',
    avatar VARCHAR(255) COMMENT '头像URL',
    role VARCHAR(20) NOT NULL DEFAULT 'ADMIN' COMMENT '角色：SUPER_ADMIN,ADMIN,STAFF',
    status INT NOT NULL DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    last_login_time DATETIME COMMENT '最后登录时间',
    login_ip VARCHAR(50) COMMENT '登录IP',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted INT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    INDEX idx_username (username),
    INDEX idx_status (status),
    INDEX idx_deleted (deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='管理员表';

-- 会员表
CREATE TABLE IF NOT EXISTS gym_member (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    member_no VARCHAR(20) NOT NULL UNIQUE COMMENT '会员编号',
    name VARCHAR(50) NOT NULL COMMENT '姓名',
    phone VARCHAR(20) NOT NULL COMMENT '手机号',
    gender INT COMMENT '性别：0-女，1-男',
    age INT COMMENT '年龄',
    id_card VARCHAR(18) COMMENT '身份证号',
    emergency_contact VARCHAR(50) COMMENT '紧急联系人',
    emergency_phone VARCHAR(20) COMMENT '紧急联系电话',
    address VARCHAR(200) COMMENT '地址',
    membership_type VARCHAR(20) NOT NULL COMMENT '会员类型：MINUTE,WEEK,MONTH,YEAR',
    remaining_time INT DEFAULT 0 COMMENT '剩余时间（分钟）',
    total_recharge DECIMAL(10,2) DEFAULT 0.00 COMMENT '总充值金额',
    status INT NOT NULL DEFAULT 1 COMMENT '状态：0-禁用，1-正常，2-过期',
    expire_time DATETIME COMMENT '过期时间',
    last_checkin_time DATETIME COMMENT '最后签到时间',
    checkin_count INT DEFAULT 0 COMMENT '签到次数',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted INT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    INDEX idx_member_no (member_no),
    INDEX idx_phone (phone),
    INDEX idx_membership_type (membership_type),
    INDEX idx_status (status),
    INDEX idx_deleted (deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='会员表';

-- 充值记录表
CREATE TABLE IF NOT EXISTS gym_recharge_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    member_id BIGINT NOT NULL COMMENT '会员ID',
    member_name VARCHAR(50) NOT NULL COMMENT '会员姓名',
    member_phone VARCHAR(20) NOT NULL COMMENT '会员手机号',
    recharge_type VARCHAR(20) NOT NULL COMMENT '充值类型：MINUTE,WEEK,MONTH,YEAR',
    recharge_amount DECIMAL(10,2) NOT NULL COMMENT '充值金额',
    recharge_time INT NOT NULL COMMENT '充值时长（分钟或天数）',
    payment_method VARCHAR(20) NOT NULL COMMENT '支付方式：CASH,ALIPAY,WECHAT,CARD',
    payment_status INT NOT NULL DEFAULT 1 COMMENT '支付状态：0-待支付，1-已支付，2-已退款',
    operator_id BIGINT NOT NULL COMMENT '操作员ID',
    operator_name VARCHAR(50) NOT NULL COMMENT '操作员姓名',
    remark VARCHAR(200) COMMENT '备注',
    order_no VARCHAR(32) NOT NULL UNIQUE COMMENT '订单号',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted INT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    INDEX idx_member_id (member_id),
    INDEX idx_recharge_type (recharge_type),
    INDEX idx_payment_status (payment_status),
    INDEX idx_operator_id (operator_id),
    INDEX idx_order_no (order_no),
    INDEX idx_create_time (create_time),
    INDEX idx_deleted (deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='充值记录表';

-- 插入默认管理员账户
INSERT INTO sys_admin (username, password, real_name, email, phone, role, status) VALUES 
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iKXiGiUqx6tHBpaLNxIgJgFk6Jiq', 'BlackPink管理员', 'admin@blackpink.gym', '13800138000', 'SUPER_ADMIN', 1)
ON DUPLICATE KEY UPDATE username = username;

-- 插入测试会员数据
INSERT INTO gym_member (member_no, name, phone, gender, age, membership_type, remaining_time, status) VALUES 
('BP001', 'Jennie Kim', '13800138001', 0, 25, 'MONTH', 1440, 1),
('BP002', 'Lisa Manoban', '13800138002', 0, 24, 'YEAR', 525600, 1),
('BP003', 'Rosé Park', '13800138003', 0, 24, 'WEEK', 10080, 1),
('BP004', 'Jisoo Kim', '13800138004', 0, 26, 'MINUTE', 300, 1)
ON DUPLICATE KEY UPDATE member_no = member_no;

-- 插入测试充值记录
INSERT INTO gym_recharge_record (member_id, member_name, member_phone, recharge_type, recharge_amount, recharge_time, payment_method, operator_id, operator_name, order_no) VALUES 
(1, 'Jennie Kim', '13800138001', 'MONTH', 299.00, 30, 'ALIPAY', 1, 'BlackPink管理员', 'BP20250606001'),
(2, 'Lisa Manoban', '13800138002', 'YEAR', 2999.00, 365, 'WECHAT', 1, 'BlackPink管理员', 'BP20250606002'),
(3, 'Rosé Park', '13800138003', 'WEEK', 99.00, 7, 'CASH', 1, 'BlackPink管理员', 'BP20250606003'),
(4, 'Jisoo Kim', '13800138004', 'MINUTE', 50.00, 300, 'CARD', 1, 'BlackPink管理员', 'BP20250606004')
ON DUPLICATE KEY UPDATE order_no = order_no; 