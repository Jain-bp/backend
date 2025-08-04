-- 门店表
CREATE TABLE IF NOT EXISTS stores (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '门店ID',
    store_name VARCHAR(100) NOT NULL COMMENT '门店名称',
    store_code VARCHAR(50) NOT NULL UNIQUE COMMENT '门店编码',
    address VARCHAR(255) NOT NULL COMMENT '门店地址',
    phone VARCHAR(20) COMMENT '联系电话',
    business_hours VARCHAR(100) DEFAULT '00:00-23:59' COMMENT '营业时间',
    description TEXT COMMENT '门店描述',
    status TINYINT DEFAULT 1 COMMENT '门店状态：1-营业中，0-暂停营业',
    is_default TINYINT DEFAULT 0 COMMENT '是否默认门店：1-是，0-否',
    sort_order INT DEFAULT 0 COMMENT '排序序号',
    max_capacity INT DEFAULT 50 COMMENT '最大容量',
    busy_threshold INT DEFAULT 30 COMMENT '繁忙阈值',
    full_threshold INT DEFAULT 45 COMMENT '爆满阈值',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='门店信息表';

-- 插入示例数据
INSERT INTO stores (store_name, store_code, address, phone, business_hours, description, status, is_default, sort_order, max_capacity, busy_threshold, full_threshold) VALUES
('京东店', 'JD001', '北京市亦庄经济技术开发区科创十三街凯工大厦3号楼207', '18910477653', '00:00-23:59', 'BlackPink铁馆京东店，24小时自助健身服务', 1, 1, 1, 50, 30, 45),
('朝阳店', 'CY001', '北京市朝阳区建国路88号SOHO现代城', '18910477654', '06:00-22:00', 'BlackPink铁馆朝阳店，专业健身服务', 1, 0, 2, 60, 35, 50),
('海淀店', 'HD001', '北京市海淀区中关村大街27号中关村大厦', '18910477655', '06:00-22:00', 'BlackPink铁馆海淀店，科技园区健身首选', 1, 0, 3, 40, 25, 35); 