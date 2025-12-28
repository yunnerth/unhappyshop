-- data.sql
-- 创建用户表
CREATE TABLE IF NOT EXISTS users (
                                     id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                     username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    email VARCHAR(100),
    role VARCHAR(20) DEFAULT 'USER',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
    );

-- 创建商品表

CREATE TABLE IF NOT EXISTS products (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(200) NOT NULL,
    description TEXT,
    price DECIMAL(10,2) NOT NULL,
    stock INT DEFAULT 0,
    image_url VARCHAR(500),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_product_name (name)
);

-- 防止重复，插入前清空商品表
DELETE FROM cart_items;
DELETE FROM products;

-- 创建订单表（如果需要）
CREATE TABLE IF NOT EXISTS orders (
                                      id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                      user_id BIGINT NOT NULL,
                                      total_amount DECIMAL(10,2) NOT NULL,
    status VARCHAR(50) DEFAULT 'PENDING',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id)
    );

-- 插入测试用户（密码都是：123456）
INSERT INTO users (username, password, email, role) VALUES
                                                        ('admin', '$2a$10$8TpcWqyG1SLtv0IzU5ug9ugjuqGAUiUyWxqt0jPFx6b89s7UFofDi', 'admin@example.com', 'ADMIN'),
                                                        ('user1', '$2a$10$8TpcWqyG1SLtv0IzU5ug9ugjuqGAUiUyWxqt0jPFx6b89s7UFofDi', 'user1@example.com', 'USER')
    ON DUPLICATE KEY UPDATE
                         password = VALUES(password),
                         email = VALUES(email),
                         role = VALUES(role);

-- 插入测试商品
INSERT INTO products (name, description, price, stock, image_url) VALUES
    ('iPhone 15 Pro', '苹果最新旗舰手机', 8999.00, 100, "1.jpg"),
    ('MacBook Air M2', '轻薄笔记本', 9499.00, 50, "2.jpg"),
    ('AirPods Pro', '无线降噪耳机', 1899.00, 200, "3.jpg"),
    ('iPad Air', '平板电脑', 4799.00, 80, "4.jpg"),
    ('Apple Watch Series 9', '智能手表', 2999.00, 150, "5.jpg"),
    ('华为 Mate 60 Pro', '华为旗舰手机', 6999.00, 120, "6.jpg"),
    ('小米 14', '小米高性能手机', 4299.00, 110, "7.jpg"),
    ('戴尔 XPS 13', '超轻薄笔记本', 7999.00, 40, "8.jpg"),
    ('索尼 WH-1000XM5', '旗舰降噪耳机', 2999.00, 60, "9.jpg"),
    ('任天堂 Switch OLED', '游戏主机', 2599.00, 70, "10.jpg"),
    ('美的智能空调', '节能变频空调', 3999.00, 25, "11.jpg"),
    ('小米扫地机器人', '智能家居清洁', 1999.00, 80, "12.jpg"),
    ('飞利浦电动牙刷', '智能护齿', 499.00, 150, "13.jpg"),
    ('九阳破壁机', '多功能料理机', 899.00, 60, "14.jpg"),
    ('海尔冰箱', '大容量双开门冰箱', 4999.00, 20, "15.jpg"),
    ('格力取暖器', '智能温控取暖器', 699.00, 100, "16.jpg"),
    ('松下电饭煲', 'IH加热智能电饭煲', 1299.00, 90, "17.jpg"),
    ('佳能 EOS R8', '全画幅微单相机', 8999.00, 15, "18.jpg"),
    ('大疆 Air 3', '双主摄无人机', 7999.00, 10, "19.jpg")
    ON DUPLICATE KEY UPDATE
                         description = VALUES(description),
                         price = VALUES(price),
                         stock = VALUES(stock),
                         image_url = VALUES(image_url);