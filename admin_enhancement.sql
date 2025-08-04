-- 管理员模块增强 - 数据库脚本

-- 创建操作日志表
CREATE TABLE IF NOT EXISTS operation_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    operator_id BIGINT NOT NULL COMMENT '操作员ID',
    operator_name VARCHAR(50) NOT NULL COMMENT '操作员姓名',
    operator_role VARCHAR(20) NOT NULL COMMENT '操作员角色',
    operation_type VARCHAR(50) NOT NULL COMMENT '操作类型：CREATE,UPDATE,DELETE,QUERY,LOGIN,LOGOUT等',
    operation_desc VARCHAR(200) NOT NULL COMMENT '操作描述',
    target_type VARCHAR(50) COMMENT '目标类型：ADMIN,MEMBER,RECHARGE等',
    target_id VARCHAR(100) COMMENT '目标ID',
    target_name VARCHAR(100) COMMENT '目标名称',
    request_method VARCHAR(10) COMMENT '请求方法：GET,POST,PUT,DELETE',
    request_url VARCHAR(500) COMMENT '请求URL',
    request_params TEXT COMMENT '请求参数',
    response_result TEXT COMMENT '响应结果',
    operation_status INT NOT NULL DEFAULT 1 COMMENT '操作状态：1-成功，0-失败',
    error_message TEXT COMMENT '错误信息',
    operation_time BIGINT COMMENT '操作耗时（毫秒）',
    client_ip VARCHAR(50) COMMENT '客户端IP',
    user_agent VARCHAR(500) COMMENT '用户代理',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    deleted INT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    INDEX idx_operator_id (operator_id),
    INDEX idx_operation_type (operation_type),
    INDEX idx_target_type (target_type),
    INDEX idx_create_time (create_time),
    INDEX idx_deleted (deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='操作日志表';

-- 为现有admin表添加更多字段（如果不存在）
ALTER TABLE admin 
ADD COLUMN IF NOT EXISTS last_password_change DATETIME COMMENT '最后修改密码时间',
ADD COLUMN IF NOT EXISTS login_attempts INT DEFAULT 0 COMMENT '登录尝试次数',
ADD COLUMN IF NOT EXISTS locked_until DATETIME COMMENT '锁定到期时间',
ADD COLUMN IF NOT EXISTS password_expire_time DATETIME COMMENT '密码过期时间';

-- 创建角色权限表（可选，用于更复杂的权限管理）
CREATE TABLE IF NOT EXISTS role_permission (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    role_code VARCHAR(50) NOT NULL COMMENT '角色代码',
    permission_code VARCHAR(100) NOT NULL COMMENT '权限代码',
    permission_name VARCHAR(100) NOT NULL COMMENT '权限名称',
    permission_desc VARCHAR(200) COMMENT '权限描述',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted INT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    UNIQUE KEY uk_role_permission (role_code, permission_code, deleted),
    INDEX idx_role_code (role_code),
    INDEX idx_permission_code (permission_code),
    INDEX idx_deleted (deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色权限表';

-- 插入默认权限数据
INSERT IGNORE INTO role_permission (role_code, permission_code, permission_name, permission_desc) VALUES
-- 超级管理员权限
('SUPER_ADMIN', 'admin:create', '创建管理员', '可以创建新的管理员账户'),
('SUPER_ADMIN', 'admin:update', '更新管理员', '可以修改管理员信息'),
('SUPER_ADMIN', 'admin:delete', '删除管理员', '可以删除管理员账户'),
('SUPER_ADMIN', 'admin:view', '查看管理员', '可以查看管理员列表和详情'),
('SUPER_ADMIN', 'admin:reset-password', '重置密码', '可以重置管理员密码'),
('SUPER_ADMIN', 'admin:toggle-status', '启用禁用', '可以启用或禁用管理员账户'),
('SUPER_ADMIN', 'member:*', '会员管理', '拥有所有会员管理权限'),
('SUPER_ADMIN', 'recharge:*', '充值管理', '拥有所有充值管理权限'),
('SUPER_ADMIN', 'statistics:*', '统计分析', '拥有所有统计分析权限'),
('SUPER_ADMIN', 'fitness:*', '健身管理', '拥有所有健身管理权限'),

-- 管理员权限
('ADMIN', 'admin:view', '查看管理员', '可以查看管理员列表和详情'),
('ADMIN', 'admin:update', '更新管理员', '可以修改自己的信息'),
('ADMIN', 'member:*', '会员管理', '拥有所有会员管理权限'),
('ADMIN', 'recharge:*', '充值管理', '拥有所有充值管理权限'),
('ADMIN', 'statistics:view', '查看统计', '可以查看统计信息'),
('ADMIN', 'fitness:*', '健身管理', '拥有所有健身管理权限'),

-- 员工权限
('STAFF', 'member:view', '查看会员', '可以查看会员信息'),
('STAFF', 'member:create', '创建会员', '可以创建新会员'),
('STAFF', 'member:update', '更新会员', '可以修改会员信息'),
('STAFF', 'recharge:view', '查看充值', '可以查看充值记录'),
('STAFF', 'recharge:create', '创建充值', '可以为会员充值'),
('STAFF', 'fitness:view', '查看健身', '可以查看健身计划');

-- 创建管理员登录日志表
CREATE TABLE IF NOT EXISTS admin_login_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    admin_id BIGINT NOT NULL COMMENT '管理员ID',
    username VARCHAR(50) NOT NULL COMMENT '用户名',
    login_ip VARCHAR(50) COMMENT '登录IP',
    login_location VARCHAR(100) COMMENT '登录地点',
    user_agent VARCHAR(500) COMMENT '用户代理',
    login_status INT NOT NULL COMMENT '登录状态：1-成功，0-失败',
    login_message VARCHAR(200) COMMENT '登录信息',
    login_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '登录时间',
    INDEX idx_admin_id (admin_id),
    INDEX idx_username (username),
    INDEX idx_login_status (login_status),
    INDEX idx_login_time (login_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='管理员登录日志表'; 