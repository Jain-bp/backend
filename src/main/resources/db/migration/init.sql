-- BlackPink 24H铁馆数据库初始化脚本

-- 创建数据库
CREATE DATABASE IF NOT EXISTS blackpink_gym DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE blackpink_gym;

-- 管理员表
CREATE TABLE admin (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码（加密）',
    real_name VARCHAR(50) NOT NULL COMMENT '真实姓名',
    email VARCHAR(100) COMMENT '邮箱',
    phone VARCHAR(20) COMMENT '手机号',
    role VARCHAR(20) NOT NULL DEFAULT 'ADMIN' COMMENT '角色：SUPER_ADMIN, ADMIN, STAFF',
    status TINYINT DEFAULT 1 COMMENT '状态：0-禁用 1-启用',
    avatar VARCHAR(255) COMMENT '头像地址',
    last_login_time DATETIME COMMENT '最后登录时间',
    last_login_ip VARCHAR(50) COMMENT '最后登录IP',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：0-正常 1-删除'
) COMMENT '管理员表';

-- 会员表
CREATE TABLE member (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    member_no VARCHAR(20) NOT NULL UNIQUE COMMENT '会员编号',
    name VARCHAR(50) NOT NULL COMMENT '姓名',
    phone VARCHAR(20) NOT NULL COMMENT '手机号',
    email VARCHAR(100) COMMENT '邮箱',
    gender TINYINT COMMENT '性别：0-女 1-男',
    birthday DATE COMMENT '生日',
    id_card VARCHAR(18) COMMENT '身份证号',
    emergency_contact VARCHAR(50) COMMENT '紧急联系人',
    emergency_phone VARCHAR(20) COMMENT '紧急联系电话',
    remaining_minutes INT DEFAULT 0 COMMENT '剩余分钟数',
    membership_type VARCHAR(20) COMMENT '会员类型：MINUTE, WEEK, MONTH, YEAR',
    membership_expire_time DATETIME COMMENT '会员到期时间',
    status TINYINT DEFAULT 1 COMMENT '状态：0-禁用 1-正常 2-过期',
    total_recharge DECIMAL(10,2) DEFAULT 0.00 COMMENT '总充值金额',
    avatar VARCHAR(255) COMMENT '头像地址',
    register_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：0-正常 1-删除'
) COMMENT '会员表';

-- 充值记录表
CREATE TABLE recharge_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    member_id BIGINT NOT NULL COMMENT '会员ID',
    recharge_type VARCHAR(20) NOT NULL COMMENT '充值类型：MINUTE, WEEK, MONTH, YEAR',
    amount DECIMAL(10,2) NOT NULL COMMENT '充值金额',
    minutes INT COMMENT '获得分钟数（按分钟计时）',
    days INT COMMENT '获得天数（周卡/月卡/年卡）',
    payment_method VARCHAR(20) COMMENT '支付方式：CASH, ALIPAY, WECHAT, CARD',
    payment_status TINYINT DEFAULT 0 COMMENT '支付状态：0-待支付 1-已支付 2-已退款',
    order_no VARCHAR(50) COMMENT '订单号',
    description VARCHAR(255) COMMENT '充值说明',
    admin_id BIGINT COMMENT '操作管理员ID',
    admin_name VARCHAR(50) COMMENT '操作管理员姓名',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：0-正常 1-删除',
    FOREIGN KEY (member_id) REFERENCES member(id),
    FOREIGN KEY (admin_id) REFERENCES admin(id)
) COMMENT '充值记录表';

-- 使用记录表
CREATE TABLE usage_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    member_id BIGINT NOT NULL COMMENT '会员ID',
    member_no VARCHAR(20) NOT NULL COMMENT '会员编号',
    start_time DATETIME NOT NULL COMMENT '开始时间',
    end_time DATETIME COMMENT '结束时间',
    duration_minutes INT COMMENT '使用时长（分钟）',
    equipment_info VARCHAR(255) COMMENT '使用设备信息',
    admin_id BIGINT COMMENT '操作管理员ID',
    admin_name VARCHAR(50) COMMENT '操作管理员姓名',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：0-正常 1-删除',
    FOREIGN KEY (member_id) REFERENCES member(id),
    FOREIGN KEY (admin_id) REFERENCES admin(id)
) COMMENT '使用记录表';

-- 插入默认管理员账户
INSERT INTO admin (username, password, real_name, email, role, status) VALUES 
('admin', 'admin123', '系统管理员', 'admin@blackpink-gym.com', 'SUPER_ADMIN', 1);
-- 默认密码为：admin123

-- 插入测试会员数据
INSERT INTO member (member_no, name, phone, gender, membership_type, remaining_minutes, status) VALUES
('BP001', '张小美', '13800138001', 0, 'MONTH', 1800, 1),
('BP002', '李健身', '13800138002', 1, 'YEAR', 5400, 1),
('BP003', '王运动', '13800138003', 1, 'WEEK', 600, 1);

-- 创建索引
CREATE INDEX idx_member_phone ON member(phone);
CREATE INDEX idx_member_no ON member(member_no);
CREATE INDEX idx_recharge_member_id ON recharge_record(member_id);
CREATE INDEX idx_usage_member_id ON usage_record(member_id);
CREATE INDEX idx_admin_username ON admin(username); 