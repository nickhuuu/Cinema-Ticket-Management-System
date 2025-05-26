-- 清理影院表数据
DELETE FROM cinema;
-- 重置自增ID
ALTER TABLE cinema AUTO_INCREMENT = 1;
-- 插入测试影院
INSERT INTO cinema (id, username, password, name, address, phone, create_time, role) 
VALUES (1, 'testCinema', '123456', '测试影院', '测试地址', '13900139000', NOW(), 'CINEMA');

-- 清理放映厅表数据
DELETE FROM room;
-- 重置自增ID
ALTER TABLE room AUTO_INCREMENT = 1;
-- 插入测试放映厅
INSERT INTO room (id, cinema_id, name, capacity, create_time) 
VALUES (1, 1, '1号厅', 100, NOW()); 