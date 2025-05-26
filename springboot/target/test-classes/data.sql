-- 测试数据初始化脚本

-- 用户数据
INSERT INTO `user` (id, username, password, name, role, phone, email, account, create_time, update_time)
VALUES 
(1, 'testuser', '123456', '测试用户', 'USER', '13800138000', 'test@example.com', 1000.0, NOW(), NOW()),
(2, 'testuser2', '123456', '测试用户2', 'USER', '13800138001', 'test2@example.com', 500.0, NOW(), NOW());

-- 管理员数据
INSERT INTO `admin` (id, username, password, name, role, phone, email, create_time, update_time)
VALUES 
(1, 'admin', '123456', '管理员', 'ADMIN', '13900139000', 'admin@example.com', NOW(), NOW());

-- 地区数据
INSERT INTO `area` (id, name)
VALUES 
(1, '中国大陆'),
(2, '美国'),
(3, '日本'),
(4, '韩国');

-- 类型数据
INSERT INTO `type` (id, name)
VALUES 
(1, '动作'),
(2, '喜剧'),
(3, '爱情'),
(4, '科幻'),
(5, '动画');

-- 演员数据
INSERT INTO `actor` (id, name, avatar, create_time, update_time)
VALUES 
(1, '测试演员1', 'avatar1.jpg', NOW(), NOW()),
(2, '测试演员2', 'avatar2.jpg', NOW(), NOW()),
(3, '测试演员3', 'avatar3.jpg', NOW(), NOW());

-- 电影数据
INSERT INTO `film` (id, name, poster, duration, intro, language, director, area_id, score, release_time, status, create_time, update_time)
VALUES 
(1, '测试电影1', 'poster1.jpg', 120, '测试电影1简介', '中文', '测试导演1', 1, 8.5, '2023-01-01', 1, NOW(), NOW()),
(2, '测试电影2', 'poster2.jpg', 110, '测试电影2简介', '英文', '测试导演2', 2, 7.8, '2023-02-01', 1, NOW(), NOW());

-- 电影-演员关联
INSERT INTO `film_actor` (film_id, actor_id)
VALUES 
(1, 1),
(1, 2),
(2, 2),
(2, 3);

-- 电影-类型关联
INSERT INTO `film_type` (film_id, type_id)
VALUES 
(1, 1),
(1, 4),
(2, 2),
(2, 3);

-- 影院数据
INSERT INTO `cinema` (id, name, address, phone, province, city, area, create_time, update_time)
VALUES 
(1, '测试影院1', '测试地址1', '010-12345678', '北京', '北京', '海淀区', NOW(), NOW()),
(2, '测试影院2', '测试地址2', '021-12345678', '上海', '上海', '浦东新区', NOW(), NOW());

-- 放映厅数据
INSERT INTO `room` (id, name, cinema_id, seats_count)
VALUES 
(1, '1号厅', 1, 100),
(2, '2号厅', 1, 80),
(3, '1号厅', 2, 120);

-- 排片数据
INSERT INTO `film_show` (id, film_id, cinema_id, room_id, show_time, end_time, price, create_time, update_time)
VALUES 
(1, 1, 1, 1, '2023-07-15 10:00:00', '2023-07-15 12:00:00', 45.0, NOW(), NOW()),
(2, 1, 1, 2, '2023-07-15 13:00:00', '2023-07-15 15:00:00', 45.0, NOW(), NOW()),
(3, 2, 2, 3, '2023-07-15 14:00:00', '2023-07-15 16:00:00', 50.0, NOW(), NOW());

-- 订单数据
INSERT INTO `orders` (id, user_id, film_id, cinema_id, room_id, film_show_id, seat, total_price, status, create_time, update_time)
VALUES 
(1, 1, 1, 1, 1, 1, '1,1', 45.0, 1, '2023-07-14 15:00:00', '2023-07-14 15:00:00'),
(2, 1, 1, 1, 2, 2, '2,3', 45.0, 1, '2023-07-14 16:00:00', '2023-07-14 16:00:00'),
(3, 2, 2, 2, 3, 3, '5,5', 50.0, 1, '2023-07-14 14:30:00', '2023-07-14 14:30:00');

-- 评分数据
INSERT INTO `score` (id, user_id, film_id, score, create_time, update_time)
VALUES 
(1, 1, 1, 8.0, NOW(), NOW()),
(2, 2, 1, 9.0, NOW(), NOW()),
(3, 1, 2, 7.5, NOW(), NOW());

-- 收藏数据
INSERT INTO `collect` (id, user_id, film_id, create_time, update_time)
VALUES 
(1, 1, 1, NOW(), NOW()),
(2, 1, 2, NOW(), NOW()),
(3, 2, 1, NOW(), NOW());

-- 公告数据
INSERT INTO `notice` (id, title, content, create_time, update_time)
VALUES 
(1, '测试公告1', '测试公告内容1', NOW(), NOW()),
(2, '测试公告2', '测试公告内容2', NOW(), NOW()); 