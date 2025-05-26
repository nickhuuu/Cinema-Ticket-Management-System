-- 清理订单表数据
DELETE FROM orders;
-- 重置自增ID
ALTER TABLE orders AUTO_INCREMENT = 1;
-- 插入测试订单
INSERT INTO orders (id, order_no, film_id, show_id, cinema_id, room_id, user_id, seat_info, status, price, create_time) 
VALUES (1, 'ORD202301010001', 1, 1, 1, 1, 1, 'A1,A2', '已支付', 80.0, NOW());

INSERT INTO orders (id, order_no, film_id, show_id, cinema_id, room_id, user_id, seat_info, status, price, create_time) 
VALUES (2, 'ORD202301010002', 2, 2, 1, 1, 1, 'B1,B2', '已支付', 90.0, NOW()); 