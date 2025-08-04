-- 私教信息表
CREATE TABLE IF NOT EXISTS trainers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '私教ID',
    name VARCHAR(50) NOT NULL COMMENT '私教姓名',
    phone VARCHAR(20) COMMENT '联系电话',
    specialty VARCHAR(100) COMMENT '专业特长',
    description TEXT COMMENT '私教介绍',
    avatar VARCHAR(255) COMMENT '头像URL',
    price_per_hour DECIMAL(10,2) NOT NULL COMMENT '每小时价格',
    status TINYINT DEFAULT 1 COMMENT '状态：1-在职，0-离职',
    store_id BIGINT COMMENT '所属门店ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_store_id (store_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='私教信息表';

-- 私教套餐表
CREATE TABLE IF NOT EXISTS trainer_packages (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '套餐ID',
    package_name VARCHAR(100) NOT NULL COMMENT '套餐名称',
    package_type VARCHAR(20) NOT NULL COMMENT '套餐类型：TRAINER_COURSE',
    course_count INT NOT NULL COMMENT '课程节数',
    total_price DECIMAL(10,2) NOT NULL COMMENT '套餐总价',
    unit_price DECIMAL(10,2) NOT NULL COMMENT '单节课价格',
    validity_days INT DEFAULT 365 COMMENT '有效期天数',
    description TEXT COMMENT '套餐描述',
    status TINYINT DEFAULT 1 COMMENT '状态：1-有效，0-无效',
    sort_order INT DEFAULT 0 COMMENT '排序序号',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='私教套餐表';

-- 会员私教课程表
CREATE TABLE IF NOT EXISTS member_trainer_courses (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '课程ID',
    member_id BIGINT NOT NULL COMMENT '会员ID',
    trainer_id BIGINT NOT NULL COMMENT '私教ID',
    package_id BIGINT COMMENT '套餐ID',
    total_courses INT NOT NULL COMMENT '总课时数',
    used_courses INT DEFAULT 0 COMMENT '已使用课时数',
    remaining_courses INT NOT NULL COMMENT '剩余课时数',
    unit_price DECIMAL(10,2) NOT NULL COMMENT '单节课价格',
    expire_time DATETIME COMMENT '过期时间',
    status TINYINT DEFAULT 1 COMMENT '状态：1-有效，0-过期',
    purchase_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '购买时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_member_id (member_id),
    INDEX idx_trainer_id (trainer_id),
    INDEX idx_package_id (package_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员私教课程表';

-- 私教课程预约表
CREATE TABLE IF NOT EXISTS trainer_course_bookings (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '预约ID',
    member_id BIGINT NOT NULL COMMENT '会员ID',
    trainer_id BIGINT NOT NULL COMMENT '私教ID',
    member_course_id BIGINT NOT NULL COMMENT '会员课程ID',
    booking_date DATE NOT NULL COMMENT '预约日期',
    start_time TIME NOT NULL COMMENT '开始时间',
    end_time TIME NOT NULL COMMENT '结束时间',
    duration INT DEFAULT 60 COMMENT '课程时长(分钟)',
    status VARCHAR(20) DEFAULT 'BOOKED' COMMENT '状态：BOOKED-已预约，COMPLETED-已完成，CANCELLED-已取消',
    notes TEXT COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_member_id (member_id),
    INDEX idx_trainer_id (trainer_id),
    INDEX idx_booking_date (booking_date),
    INDEX idx_member_course_id (member_course_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='私教课程预约表';

-- 私教课程记录表
CREATE TABLE IF NOT EXISTS trainer_course_records (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '记录ID',
    booking_id BIGINT NOT NULL COMMENT '预约ID',
    member_id BIGINT NOT NULL COMMENT '会员ID',
    trainer_id BIGINT NOT NULL COMMENT '私教ID',
    course_date DATE NOT NULL COMMENT '上课日期',
    start_time TIME NOT NULL COMMENT '开始时间',
    end_time TIME NOT NULL COMMENT '结束时间',
    actual_duration INT COMMENT '实际时长(分钟)',
    course_content TEXT COMMENT '课程内容',
    member_feedback TEXT COMMENT '会员反馈',
    trainer_notes TEXT COMMENT '教练备注',
    rating TINYINT COMMENT '评分(1-5)',
    status VARCHAR(20) DEFAULT 'COMPLETED' COMMENT '状态：COMPLETED-已完成',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_member_id (member_id),
    INDEX idx_trainer_id (trainer_id),
    INDEX idx_course_date (course_date),
    INDEX idx_booking_id (booking_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='私教课程记录表';

-- 插入示例私教数据
INSERT INTO trainers (name, phone, specialty, description, avatar, price_per_hour, store_id) VALUES
('李强', '13800138001', '增肌塑形,力量训练', '5年健身教练经验，擅长增肌塑形和力量训练，帮助多位学员达成健身目标', '/images/trainer1.jpg', 200.00, 1),
('王美丽', '13800138002', '减脂瘦身,有氧训练', '专业瑜伽和有氧训练教练，擅长减脂瘦身，温柔耐心的教学风格', '/images/trainer2.jpg', 180.00, 1),
('张伟', '13800138003', '功能训练,康复训练', '运动康复专业背景，擅长功能性训练和运动康复，适合各年龄段学员', '/images/trainer3.jpg', 220.00, 1),
('刘芳', '13800138004', '普拉提,核心训练', '普拉提认证教练，专注核心力量训练，帮助改善体态和身体稳定性', '/images/trainer4.jpg', 190.00, 2),
('陈浩', '13800138005', '综合格斗,体能训练', '前职业格斗运动员，擅长综合格斗和高强度体能训练', '/images/trainer5.jpg', 250.00, 2);

-- 插入示例私教套餐数据
INSERT INTO trainer_packages (package_name, package_type, course_count, total_price, unit_price, validity_days, description, sort_order) VALUES
('私教体验课', 'TRAINER_COURSE', 1, 180.00, 180.00, 30, '单节私教体验课，适合初次尝试私教服务的会员', 1),
('私教入门套餐', 'TRAINER_COURSE', 4, 720.00, 180.00, 60, '4节私教课程，适合初学者建立基础', 2),
('私教进阶套餐', 'TRAINER_COURSE', 8, 1440.00, 180.00, 90, '8节私教课程，系统性训练计划', 3),
('私教月度套餐', 'TRAINER_COURSE', 12, 2040.00, 170.00, 120, '12节私教课程，月度训练计划，享受优惠价格', 4),
('私教季度套餐', 'TRAINER_COURSE', 24, 3840.00, 160.00, 180, '24节私教课程，季度系统训练，最优惠价格', 5),
('私教年度VIP', 'TRAINER_COURSE', 48, 7200.00, 150.00, 365, '48节私教课程，年度VIP服务，专属教练指导', 6); 