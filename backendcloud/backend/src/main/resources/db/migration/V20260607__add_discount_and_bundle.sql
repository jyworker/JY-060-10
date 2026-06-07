-- 皮肤表新增库存字段
ALTER TABLE skin ADD COLUMN stock INT DEFAULT 0 COMMENT '库存数量';

-- 限时折扣表
CREATE TABLE IF NOT EXISTS skin_discount (
    id INT AUTO_INCREMENT PRIMARY KEY,
    skin_id INT NOT NULL COMMENT '皮肤ID',
    discount_rate FLOAT NOT NULL COMMENT '折扣率 0-1',
    start_time DATETIME NOT NULL COMMENT '开始时间',
    end_time DATETIME NOT NULL COMMENT '结束时间',
    limit_per_user INT DEFAULT NULL COMMENT '每人限购数量',
    stock INT DEFAULT 0 COMMENT '折扣库存',
    sold_count INT DEFAULT 0 COMMENT '已售数量',
    status INT DEFAULT 1 COMMENT '状态 1启用 0禁用',
    INDEX idx_skin_id (skin_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='限时折扣表';

-- 皮肤套装表
CREATE TABLE IF NOT EXISTS skin_bundle (
    id INT AUTO_INCREMENT PRIMARY KEY,
    bundle_name VARCHAR(100) NOT NULL COMMENT '套装名称',
    bundle_img VARCHAR(255) DEFAULT NULL COMMENT '套装图片',
    bundle_price INT NOT NULL COMMENT '套装价格',
    original_price INT DEFAULT 0 COMMENT '原价总和',
    start_time DATETIME DEFAULT NULL COMMENT '开始时间',
    end_time DATETIME DEFAULT NULL COMMENT '结束时间',
    stock INT DEFAULT 0 COMMENT '套装库存',
    sold_count INT DEFAULT 0 COMMENT '已售数量',
    status INT DEFAULT 1 COMMENT '状态 1启用 0禁用',
    description VARCHAR(500) DEFAULT NULL COMMENT '描述',
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='皮肤套装表';

-- 套装包含皮肤表
CREATE TABLE IF NOT EXISTS skin_bundle_item (
    id INT AUTO_INCREMENT PRIMARY KEY,
    bundle_id INT NOT NULL COMMENT '套装ID',
    skin_id INT NOT NULL COMMENT '皮肤ID',
    INDEX idx_bundle_id (bundle_id),
    INDEX idx_skin_id (skin_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='套装包含皮肤表';

-- 用户购买记录表
CREATE TABLE IF NOT EXISTS user_skin_purchase_record (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL COMMENT '用户ID',
    skin_id INT DEFAULT NULL COMMENT '皮肤ID',
    discount_id INT DEFAULT NULL COMMENT '折扣ID',
    bundle_id INT DEFAULT NULL COMMENT '套装ID',
    purchase_type INT NOT NULL COMMENT '购买类型 1普通购买 2折扣购买 3套装购买',
    price INT NOT NULL COMMENT '购买价格',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_user_id (user_id),
    INDEX idx_skin_id (skin_id),
    INDEX idx_discount_id (discount_id),
    INDEX idx_bundle_id (bundle_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户皮肤购买记录表';
