-- 清理场次表数据
DELETE FROM film_show;
-- 重置自增ID
ALTER TABLE film_show AUTO_INCREMENT = 1;
-- 插入测试场次
INSERT INTO film_show (id, film_id, cinema_id, room_id, show_time, end_time, price, seat_info, create_time) 
VALUES (1, 1, 1, 1, DATE_ADD(NOW(), INTERVAL 1 DAY), DATE_ADD(NOW(), INTERVAL 1 DAY) + INTERVAL 2 HOUR, 40.0, 'A1,A2,A3,A4,A5,B1,B2,B3,B4,B5', NOW());

INSERT INTO film_show (id, film_id, cinema_id, room_id, show_time, end_time, price, seat_info, create_time) 
VALUES (2, 2, 1, 1, DATE_ADD(NOW(), INTERVAL 2 DAY), DATE_ADD(NOW(), INTERVAL 2 DAY) + INTERVAL 2 HOUR, 45.0, 'A1,A2,A3,A4,A5,B1,B2,B3,B4,B5', NOW()); 