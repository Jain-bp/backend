-- 更新会员类型系统，删除周卡支持，保留计时、次卡、月卡、年卡
-- 更新时间：2025-01-15

-- 删除周卡相关字段
ALTER TABLE member DROP COLUMN IF EXISTS week_card_expire_time;

-- 确保会员类型字段正确
ALTER TABLE member MODIFY COLUMN membership_type VARCHAR(20) COMMENT '会员类型：MINUTE, TIMES, MONTH, YEAR';

-- 清理数据：将所有WEEK类型的会员改为MONTH类型
UPDATE member SET membership_type = 'MONTH' WHERE membership_type = 'WEEK';

-- 清理优先卡类型
UPDATE member SET priority_card_type = 'MONTH' WHERE priority_card_type = 'WEEK';

-- 确保新的会员类型优先级设置正确
UPDATE member SET priority_card_type = 
    CASE 
        WHEN times_card_remaining > 0 THEN 'TIMES'
        WHEN month_card_expire_time > NOW() THEN 'MONTH' 
        WHEN year_card_expire_time > NOW() THEN 'YEAR'
        WHEN remaining_minutes > 0 THEN 'MINUTE'
        ELSE NULL
    END
WHERE priority_card_type IS NULL OR priority_card_type = '';

-- 确保会员卡状态表也更新
UPDATE member_card_usage_log SET card_type = 'MONTH' WHERE card_type = 'WEEK'; 