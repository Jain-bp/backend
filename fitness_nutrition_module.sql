-- 健身计划表
CREATE TABLE IF NOT EXISTS fitness_plan (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    plan_name VARCHAR(100) NOT NULL COMMENT '计划名称',
    member_id BIGINT NOT NULL COMMENT '会员ID',
    member_number VARCHAR(20) COMMENT '会员编号',
    plan_type VARCHAR(20) NOT NULL COMMENT '计划类型：WEIGHT_LOSS-减脂 MUSCLE_GAIN-增肌 MAINTENANCE-维持',
    goal_description TEXT COMMENT '目标描述',
    duration_weeks INT DEFAULT 12 COMMENT '计划周期（周）',
    target_weight DECIMAL(5,2) COMMENT '目标体重',
    target_body_fat DECIMAL(5,2) COMMENT '目标体脂率',
    status VARCHAR(20) DEFAULT 'ACTIVE' COMMENT '状态：ACTIVE-进行中 COMPLETED-已完成 PAUSED-暂停',
    trainer_id BIGINT COMMENT '教练ID',
    start_date DATE COMMENT '开始日期',
    end_date DATE COMMENT '结束日期',
    notes TEXT COMMENT '备注',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '逻辑删除',
    KEY idx_member_id (member_id),
    KEY idx_member_number (member_number),
    KEY idx_plan_type (plan_type),
    KEY idx_status (status),
    KEY idx_deleted (deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='健身计划表';

-- 训练记录表
CREATE TABLE IF NOT EXISTS training_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    plan_id BIGINT NOT NULL COMMENT '健身计划ID',
    member_id BIGINT NOT NULL COMMENT '会员ID',
    exercise_name VARCHAR(100) NOT NULL COMMENT '运动项目名称',
    exercise_type VARCHAR(20) COMMENT '运动类型：CARDIO-有氧 STRENGTH-力量 FLEXIBILITY-柔韧',
    sets INT COMMENT '组数',
    reps VARCHAR(50) COMMENT '次数/时间',
    weight_kg DECIMAL(6,2) COMMENT '重量(kg)',
    duration_minutes INT COMMENT '持续时间(分钟)',
    calories_burned INT COMMENT '消耗卡路里',
    difficulty_level INT DEFAULT 1 COMMENT '难度等级 1-5',
    completion_status VARCHAR(20) DEFAULT 'COMPLETED' COMMENT '完成状态：COMPLETED-已完成 SKIPPED-跳过 PARTIAL-部分完成',
    training_date DATE NOT NULL COMMENT '训练日期',
    notes TEXT COMMENT '训练备注',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '逻辑删除',
    KEY idx_plan_id (plan_id),
    KEY idx_member_id (member_id),
    KEY idx_exercise_type (exercise_type),
    KEY idx_training_date (training_date),
    KEY idx_deleted (deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='训练记录表';

-- 体测记录表
CREATE TABLE IF NOT EXISTS body_measurement (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    member_id BIGINT NOT NULL COMMENT '会员ID',
    plan_id BIGINT COMMENT '关联健身计划ID',
    weight_kg DECIMAL(5,2) NOT NULL COMMENT '体重(kg)',
    body_fat_rate DECIMAL(5,2) COMMENT '体脂率(%)',
    muscle_mass_kg DECIMAL(5,2) COMMENT '肌肉量(kg)',
    bmr INT COMMENT '基础代谢率',
    bmi DECIMAL(4,2) COMMENT 'BMI指数',
    waist_cm DECIMAL(5,2) COMMENT '腰围(cm)',
    chest_cm DECIMAL(5,2) COMMENT '胸围(cm)',
    hip_cm DECIMAL(5,2) COMMENT '臀围(cm)',
    arm_cm DECIMAL(5,2) COMMENT '臂围(cm)',    
    thigh_cm DECIMAL(5,2) COMMENT '大腿围(cm)',
    measurement_date DATE NOT NULL COMMENT '测量日期',
    measurement_type VARCHAR(20) DEFAULT 'REGULAR' COMMENT '测量类型：INITIAL-初始 REGULAR-常规 FINAL-最终',
    notes TEXT COMMENT '备注',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '逻辑删除',
    KEY idx_member_id (member_id),
    KEY idx_plan_id (plan_id),
    KEY idx_measurement_date (measurement_date),
    KEY idx_measurement_type (measurement_type),
    KEY idx_deleted (deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='体测记录表';

-- 营养计划表
CREATE TABLE IF NOT EXISTS nutrition_plan (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    plan_name VARCHAR(100) NOT NULL COMMENT '营养计划名称',
    member_id BIGINT NOT NULL COMMENT '会员ID',
    fitness_plan_id BIGINT COMMENT '关联健身计划ID',
    daily_calories INT COMMENT '每日目标卡路里',
    protein_g INT COMMENT '每日蛋白质目标(g)',
    carbs_g INT COMMENT '每日碳水化合物目标(g)',
    fat_g INT COMMENT '每日脂肪目标(g)',
    fiber_g INT COMMENT '每日纤维目标(g)',
    water_ml INT DEFAULT 2000 COMMENT '每日饮水目标(ml)',
    meal_count INT DEFAULT 3 COMMENT '每日餐数',
    plan_description TEXT COMMENT '计划描述',
    dietary_restrictions TEXT COMMENT '饮食限制/过敏信息',
    status VARCHAR(20) DEFAULT 'ACTIVE' COMMENT '状态：ACTIVE-启用 INACTIVE-停用',
    start_date DATE COMMENT '开始日期',
    end_date DATE COMMENT '结束日期',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '逻辑删除',
    KEY idx_member_id (member_id),
    KEY idx_fitness_plan_id (fitness_plan_id),
    KEY idx_status (status),
    KEY idx_deleted (deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='营养计划表';

-- 饮食记录表
CREATE TABLE IF NOT EXISTS diet_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    member_id BIGINT NOT NULL COMMENT '会员ID',
    nutrition_plan_id BIGINT COMMENT '营养计划ID',
    meal_type VARCHAR(20) NOT NULL COMMENT '餐次：BREAKFAST-早餐 LUNCH-午餐 DINNER-晚餐 SNACK-加餐',
    food_name VARCHAR(100) NOT NULL COMMENT '食物名称',
    food_category VARCHAR(50) COMMENT '食物分类',
    portion_size VARCHAR(50) COMMENT '份量',
    calories INT COMMENT '卡路里',
    protein_g DECIMAL(6,2) COMMENT '蛋白质(g)',
    carbs_g DECIMAL(6,2) COMMENT '碳水化合物(g)',
    fat_g DECIMAL(6,2) COMMENT '脂肪(g)',
    fiber_g DECIMAL(6,2) COMMENT '纤维(g)',
    record_date DATE NOT NULL COMMENT '记录日期',
    meal_time TIME COMMENT '用餐时间',
    notes TEXT COMMENT '备注',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '逻辑删除',
    KEY idx_member_id (member_id),
    KEY idx_nutrition_plan_id (nutrition_plan_id),
    KEY idx_meal_type (meal_type),
    KEY idx_record_date (record_date),
    KEY idx_deleted (deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='饮食记录表';

-- 插入一些测试数据
-- 健身计划测试数据
INSERT IGNORE INTO fitness_plan (plan_name, member_id, member_number, plan_type, goal_description, duration_weeks, target_weight, target_body_fat, status, start_date, end_date) VALUES
('Jennie的减脂计划', 1, 'BP001', 'WEIGHT_LOSS', '目标减重5kg，降低体脂率到18%', 12, 50.0, 18.0, 'ACTIVE', '2024-01-01', '2024-03-24'),
('Lisa的增肌计划', 2, 'BP002', 'MUSCLE_GAIN', '增加肌肉量，提高整体力量', 16, 48.0, 16.0, 'ACTIVE', '2024-01-15', '2024-05-12'),
('Rosé的维持计划', 3, 'BP003', 'MAINTENANCE', '保持当前体型，提高体能', 8, 46.0, 20.0, 'ACTIVE', '2024-02-01', '2024-03-26');

-- 体测记录测试数据
INSERT IGNORE INTO body_measurement (member_id, plan_id, weight_kg, body_fat_rate, muscle_mass_kg, bmi, waist_cm, measurement_date, measurement_type) VALUES
(1, 1, 55.0, 22.0, 40.5, 20.8, 68.0, '2024-01-01', 'INITIAL'),
(1, 1, 53.5, 20.5, 41.0, 20.2, 66.0, '2024-02-01', 'REGULAR'),
(2, 2, 45.0, 18.0, 35.2, 18.5, 62.0, '2024-01-15', 'INITIAL'),
(3, 3, 46.5, 20.5, 36.8, 19.2, 64.0, '2024-02-01', 'INITIAL');

-- 营养计划测试数据
INSERT IGNORE INTO nutrition_plan (plan_name, member_id, fitness_plan_id, daily_calories, protein_g, carbs_g, fat_g, water_ml, meal_count, plan_description, status, start_date) VALUES
('Jennie减脂营养计划', 1, 1, 1400, 120, 140, 45, 2500, 4, '低卡高蛋白减脂计划', 'ACTIVE', '2024-01-01'),
('Lisa增肌营养计划', 2, 2, 1800, 150, 200, 60, 3000, 5, '高蛋白增肌计划', 'ACTIVE', '2024-01-15'),
('Rosé维持营养计划', 3, 3, 1600, 100, 180, 55, 2200, 3, '均衡维持计划', 'ACTIVE', '2024-02-01'); 