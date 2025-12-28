-- init-mysql.sql
-- 确保数据库存在
CREATE DATABASE IF NOT EXISTS ecommerce_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 切换到该数据库
USE ecommerce_db;

-- 授予root用户所有权限（保险起见）
GRANT ALL PRIVILEGES ON ecommerce_db.* TO 'root'@'%' WITH GRANT OPTION;
FLUSH PRIVILEGES;