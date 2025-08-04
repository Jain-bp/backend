-- 会员多计费方式支持数据库更新脚本
-- 支持同一会员同时拥有分钟计费和多种限时卡

-- 1. 修改会员表，添加多种计费方式字段
ALTER TABLE member 
ADD COLUMN times_card_remaining INT DEFAULT 0 COMMENT '次卡剩余次数',
ADD COLUMN week_card_expire_time DATETIME NULL COMMENT '周卡过期时间',
ADD COLUMN month_card_expire_time DATETIME NULL COMMENT '月卡过期时间', 
ADD COLUMN year_card_expire_time DATETIME NULL COMMENT '年卡过期时间',
ADD COLUMN priority_card_type VARCHAR(20) NULL COMMENT '当前优先使用的卡类型：TIMES, WEEK, MONTH, YEAR, MINUTE';

-- 2. 更新现有数据，将原有的membership_type和membership_expire_time迁移到对应字段
UPDATE member SET 
  times_card_remaining = CASE WHEN membership_type = 'TIMES' THEN remaining_minutes ELSE 0 END,
  week_card_expire_time = CASE WHEN membership_type = 'WEEK' THEN membership_expire_time ELSE NULL END,
  month_card_expire_time = CASE WHEN membership_type = 'MONTH' THEN membership_expire_time ELSE NULL END,
  year_card_expire_time = CASE WHEN membership_type = 'YEAR' THEN membership_expire_time ELSE NULL END,
  remaining_minutes = CASE WHEN membership_type = 'MINUTE' THEN remaining_minutes ELSE 0 END,
  priority_card_type = membership_type;

-- 3. 创建会员卡使用记录表，记录每次使用的具体卡类型
CREATE TABLE IF NOT EXISTS member_card_usage_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    member_id BIGINT NOT NULL COMMENT '会员ID',
    card_type VARCHAR(20) NOT NULL COMMENT '使用的卡类型：TIMES, WEEK, MONTH, YEAR, MINUTE',
    usage_amount INT NOT NULL COMMENT '使用数量（次数或分钟数）',
    usage_time DATETIME NOT NULL COMMENT '使用时间',
    remaining_after_usage TEXT COMMENT '使用后剩余情况（JSON格式）',
    description VARCHAR(255) COMMENT '使用说明',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (member_id) REFERENCES member(id)
) COMMENT '会员卡使用记录表';

-- 4. 修改充值记录表，添加卡类型字段（如果还没有的话）
-- 由于我们已经有recharge_type字段，这里添加次卡支持
-- 如果需要，可以在这里添加更多充值类型的支持

-- 5. 创建视图，方便查询会员的各种卡状态
CREATE OR REPLACE VIEW member_card_status AS
SELECT 
    m.id,
    m.name,
    m.phone,
    m.member_no,
    m.remaining_minutes,
    m.times_card_remaining,
    m.week_card_expire_time,
    m.month_card_expire_time,
    m.year_card_expire_time,
    m.priority_card_type,
    -- 判断各种卡是否有效
    CASE WHEN m.times_card_remaining > 0 THEN 1 ELSE 0 END as has_valid_times_card,
    CASE WHEN m.week_card_expire_time IS NOT NULL AND m.week_card_expire_time > NOW() THEN 1 ELSE 0 END as has_valid_week_card,
    CASE WHEN m.month_card_expire_time IS NOT NULL AND m.month_card_expire_time > NOW() THEN 1 ELSE 0 END as has_valid_month_card,
    CASE WHEN m.year_card_expire_time IS NOT NULL AND m.year_card_expire_time > NOW() THEN 1 ELSE 0 END as has_valid_year_card,
    CASE WHEN m.remaining_minutes > 0 THEN 1 ELSE 0 END as has_remaining_minutes,
    -- 计算当前应该优先使用的卡类型
    CASE 
        WHEN m.times_card_remaining > 0 THEN 'TIMES'
        WHEN m.week_card_expire_time IS NOT NULL AND m.week_card_expire_time > NOW() THEN 'WEEK'
        WHEN m.month_card_expire_time IS NOT NULL AND m.month_card_expire_time > NOW() THEN 'MONTH' 
        WHEN m.year_card_expire_time IS NOT NULL AND m.year_card_expire_time > NOW() THEN 'YEAR'
        WHEN m.remaining_minutes > 0 THEN 'MINUTE'
        ELSE NULL
    END as current_priority_card
FROM member m
WHERE m.deleted = 0;

-- 6. 插入测试数据，演示多卡类型支持
UPDATE member SET 
    times_card_remaining = 10,
    week_card_expire_time = DATE_ADD(NOW(), INTERVAL 1 WEEK),
    month_card_expire_time = DATE_ADD(NOW(), INTERVAL 1 MONTH),
    remaining_minutes = 300,
    priority_card_type = 'TIMES'
WHERE id = 1; 