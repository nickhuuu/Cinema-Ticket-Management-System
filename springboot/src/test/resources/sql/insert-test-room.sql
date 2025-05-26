-- 清理原有测试数据
DELETE FROM room WHERE id IN (5001, 5002) OR cinema_id = 1;

-- 插入测试放映厅数据
INSERT INTO room (id, name, cinema_id, capacity, row, col, status) VALUES 
(5001, '1号放映厅', 1, 100, 10, 10, '正常'),
(5002, '2号放映厅', 1, 80, 8, 10, '正常'); 