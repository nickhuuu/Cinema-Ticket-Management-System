-- 清理原有测试数据
DELETE FROM collect WHERE user_id IN (1001, 1002) OR film_id IN (2001, 2002);

-- 插入测试用户的收藏数据
INSERT INTO collect (id, user_id, film_id, create_time) VALUES 
(3001, 1001, 2001, '2023-01-01 10:00:00'),
(3002, 1001, 2002, '2023-01-02 11:00:00'),
(3003, 1002, 2001, '2023-01-03 12:00:00'); 