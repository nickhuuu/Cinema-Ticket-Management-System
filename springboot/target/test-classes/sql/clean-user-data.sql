-- 清理用户表数据
DELETE FROM user;
-- 重置自增ID
ALTER TABLE user AUTO_INCREMENT = 1; 