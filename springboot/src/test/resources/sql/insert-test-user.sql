-- 清理用户表数据
DELETE FROM user;
-- 重置自增ID
ALTER TABLE user AUTO_INCREMENT = 1;
-- 插入测试用户
INSERT INTO user (id, username, password, name, email, phone, avatar, create_time, role, money) 
VALUES (1, 'testUser', '123456', '测试用户', 'test@example.com', '13800138000', NULL, NOW(), 'USER', 1000.00); 