-- 为packages表添加原价格和折扣字段
USE blackpink_gym;

-- 添加原价格字段
ALTER TABLE packages ADD COLUMN original_price DECIMAL(10,2) DEFAULT NULL COMMENT '原价格（用于显示折扣）' AFTER price;

-- 添加折扣百分比字段
ALTER TABLE packages ADD COLUMN discount_percent INT DEFAULT NULL COMMENT '折扣百分比（0-100，如20表示8折）' AFTER original_price;

-- 更新一些示例数据，展示折扣效果
UPDATE packages SET original_price = 1000.00, discount_percent = 15 WHERE id = 7; -- 50次优惠卡，原价1000，现价850，15%折扣
UPDATE packages SET original_price = 1800.00, discount_percent = 17 WHERE id = 8; -- 100次超值卡，原价1800，现价1500，17%折扣
UPDATE packages SET original_price = 358.00, discount_percent = 20 WHERE id = 11; -- 月度标准卡，原价358，现价288，20%折扣
UPDATE packages SET original_price = 1000.00, discount_percent = 23 WHERE id = 12; -- 季度优惠卡，原价1000，现价768，23%折扣
UPDATE packages SET original_price = 3000.00, discount_percent = 20 WHERE id = 14; -- 年度标准卡，原价3000，现价2388，20%折扣
UPDATE packages SET original_price = 4800.00, discount_percent = 19 WHERE id = 15; -- 年度VIP卡，原价4800，现价3888，19%折扣
UPDATE packages SET original_price = 1800.00, discount_percent = 20 WHERE id = 19; -- 私教进阶套餐，原价1800，现价1440，20%折扣
UPDATE packages SET original_price = 2500.00, discount_percent = 18 WHERE id = 20; -- 私教月度套餐，原价2500，现价2040，18%折扣
UPDATE packages SET original_price = 4500.00, discount_percent = 15 WHERE id = 21; -- 私教季度套餐，原价4500，现价3840，15%折扣

-- 查看更新结果
SELECT id, package_name, price, original_price, discount_percent,
       CASE 
           WHEN original_price IS NOT NULL AND original_price > price 
           THEN CONCAT(ROUND((original_price - price) / original_price * 100, 1), '%')
           ELSE NULL 
       END AS calculated_discount
FROM packages 
WHERE original_price IS NOT NULL
ORDER BY package_type, sort_order; 