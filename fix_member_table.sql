USE blackpink_gym;

-- 检查member表是否存在open_id字段，如果不存在则添加
SET @count = (
    SELECT COUNT(*) 
    FROM INFORMATION_SCHEMA.COLUMNS 
    WHERE TABLE_SCHEMA = 'blackpink_gym' 
    AND TABLE_NAME = 'member' 
    AND COLUMN_NAME = 'open_id'
);

-- 如果字段不存在，则添加
SET @sql = CASE 
    WHEN @count = 0 THEN 'ALTER TABLE member ADD COLUMN open_id VARCHAR(100) NULL COMMENT "微信openId" AFTER phone;'
    ELSE 'SELECT "open_id field already exists" as status;'
END;

PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 显示当前member表结构
DESCRIBE member; 