DROP DATABASE IF EXISTS `community_group_buy`;
CREATE DATABASE `community_group_buy`
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_0900_ai_ci;

USE `community_group_buy`;

DROP TABLE IF EXISTS `order_item`;
DROP TABLE IF EXISTS `orders`;
DROP TABLE IF EXISTS `group_buy`;
DROP TABLE IF EXISTS `goods`;
DROP TABLE IF EXISTS `goods_type`;
DROP TABLE IF EXISTS `community_info`;
DROP TABLE IF EXISTS `user`;

CREATE TABLE `user` (
    `id` int NOT NULL AUTO_INCREMENT,
    `username` varchar(50) NOT NULL COMMENT 'login account',
    `password` varchar(100) NOT NULL COMMENT 'login password',
    `real_name` varchar(50) DEFAULT NULL COMMENT 'real name',
    `phone` varchar(20) DEFAULT NULL COMMENT 'phone',
    `address` varchar(255) DEFAULT NULL COMMENT 'default address',
    `role` tinyint NOT NULL DEFAULT 0 COMMENT '0 user, 1 admin',
    `status` tinyint NOT NULL DEFAULT 1 COMMENT '1 enabled, 0 disabled',
    `coupon_status` tinyint NOT NULL DEFAULT 0 COMMENT '0 not received, 1 unused, 2 used',
    `coupon_receive_time` datetime DEFAULT NULL COMMENT 'coupon receive time',
    `coupon_use_time` datetime DEFAULT NULL COMMENT 'coupon use time',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'create time',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='user table';

CREATE TABLE `goods_type` (
    `id` int NOT NULL AUTO_INCREMENT,
    `name` varchar(50) NOT NULL COMMENT 'type name',
    `sort` int NOT NULL DEFAULT 0 COMMENT 'sort',
    `status` tinyint NOT NULL DEFAULT 1 COMMENT '1 enabled, 0 disabled',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'create time',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='goods type table';

CREATE TABLE `goods` (
    `id` int NOT NULL AUTO_INCREMENT,
    `type_id` int NOT NULL COMMENT 'goods type id',
    `name` varchar(100) NOT NULL COMMENT 'goods name',
    `price` decimal(10,2) NOT NULL COMMENT 'original price',
    `stock` int NOT NULL DEFAULT 0 COMMENT 'stock',
    `img_url` varchar(255) DEFAULT NULL COMMENT 'image url',
    `description` text COMMENT 'description',
    `status` tinyint NOT NULL DEFAULT 1 COMMENT '1 on shelf, 0 off shelf',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'create time',
    PRIMARY KEY (`id`),
    KEY `idx_goods_type_id` (`type_id`),
    CONSTRAINT `fk_goods_type` FOREIGN KEY (`type_id`) REFERENCES `goods_type` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='goods table';

CREATE TABLE `group_buy` (
    `id` int NOT NULL AUTO_INCREMENT,
    `goods_id` int NOT NULL COMMENT 'goods id',
    `group_price` decimal(10,2) NOT NULL COMMENT 'group buy price',
    `start_time` datetime NOT NULL COMMENT 'start time',
    `end_time` datetime NOT NULL COMMENT 'end time',
    `status` tinyint NOT NULL DEFAULT 1 COMMENT '1 enabled, 0 disabled',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'create time',
    PRIMARY KEY (`id`),
    KEY `idx_group_buy_goods_id` (`goods_id`),
    CONSTRAINT `fk_group_buy_goods` FOREIGN KEY (`goods_id`) REFERENCES `goods` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='group buy table';

CREATE TABLE `orders` (
    `id` int NOT NULL AUTO_INCREMENT,
    `order_no` varchar(40) NOT NULL COMMENT 'order number',
    `user_id` int NOT NULL COMMENT 'user id',
    `total_price` decimal(10,2) NOT NULL COMMENT 'total price',
    `status` tinyint NOT NULL DEFAULT 0 COMMENT '0 unpaid, 1 paid, 2 completed, 3 canceled',
    `receiver_name` varchar(50) DEFAULT NULL COMMENT 'receiver name',
    `receiver_phone` varchar(20) DEFAULT NULL COMMENT 'receiver phone',
    `address` varchar(255) DEFAULT NULL COMMENT 'address',
    `coupon_name` varchar(50) DEFAULT NULL COMMENT 'coupon name',
    `coupon_discount` decimal(10,2) NOT NULL DEFAULT 0.00 COMMENT 'coupon discount',
    `pay_amount` decimal(10,2) NOT NULL DEFAULT 0.00 COMMENT 'pay amount',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'create time',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_orders_order_no` (`order_no`),
    KEY `idx_orders_user_id` (`user_id`),
    CONSTRAINT `fk_orders_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='orders table';

CREATE TABLE `order_item` (
    `id` int NOT NULL AUTO_INCREMENT,
    `order_id` int NOT NULL COMMENT 'order id',
    `goods_id` int NOT NULL COMMENT 'goods id',
    `goods_name` varchar(100) NOT NULL COMMENT 'goods name when ordered',
    `price` decimal(10,2) NOT NULL COMMENT 'price when ordered',
    `quantity` int NOT NULL DEFAULT 1 COMMENT 'quantity',
    `total_price` decimal(10,2) NOT NULL COMMENT 'item total price',
    PRIMARY KEY (`id`),
    KEY `idx_order_item_order_id` (`order_id`),
    KEY `idx_order_item_goods_id` (`goods_id`),
    CONSTRAINT `fk_order_item_order` FOREIGN KEY (`order_id`) REFERENCES `orders` (`id`),
    CONSTRAINT `fk_order_item_goods` FOREIGN KEY (`goods_id`) REFERENCES `goods` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='order item table';

CREATE TABLE `community_info` (
    `id` int NOT NULL AUTO_INCREMENT,
    `title` varchar(100) NOT NULL COMMENT 'title',
    `content` text NOT NULL COMMENT 'content',
    `img_url` varchar(255) DEFAULT NULL COMMENT 'image url',
    `status` tinyint NOT NULL DEFAULT 1 COMMENT '1 published, 0 hidden',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'create time',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='community info table';

INSERT INTO `user` (`username`, `password`, `real_name`, `phone`, `address`, `role`, `status`, `coupon_status`) VALUES
('admin', '123456', 'Admin', '13800000000', '后台办公室', 1, 1, 0),
('user01', '123456', 'User One', '13900000001', '幸福社区1号楼门口自提点', 0, 1, 0);

INSERT INTO `goods_type` (`name`, `sort`, `status`) VALUES
('新鲜水果', 1, 1),
('时令蔬菜', 2, 1),
('肉禽蛋奶', 3, 1),
('粮油调味', 4, 1);

INSERT INTO `goods` (`type_id`, `name`, `price`, `stock`, `img_url`, `description`, `status`) VALUES
(1, '红富士苹果 5斤', 29.90, 100, '/uploads/images/products/fuji-apple.jpg', '果肉脆甜多汁，适合家庭分享和日常补充水果。', 1),
(1, '甜橙 3kg', 26.80, 90, '/uploads/images/products/orange.jpg', '时令甜橙，果汁充足，酸甜适中，适合全家食用。', 1),
(1, '香蕉组合 2.5kg', 18.60, 110, '/uploads/images/products/banana.jpg', '软糯香甜，适合早餐、加餐和儿童水果补充。', 1),
(1, '无籽葡萄 2kg', 35.90, 70, '/uploads/images/products/grape.jpg', '颗粒饱满，入口清甜，清洗后即可食用。', 1),
(2, '上海青 2斤', 8.80, 120, '/uploads/images/products/shanghai-greens.jpg', '当日新鲜采摘，口感清爽鲜嫩，适合清炒或做汤。', 1),
(2, '番茄篮 2.5kg', 16.90, 95, '/uploads/images/products/tomato.jpg', '酸甜多汁，适合炒菜、煲汤和凉拌。', 1),
(2, '黄瓜 2kg', 12.80, 100, '/uploads/images/products/cucumber.jpg', '清脆爽口，适合凉拌、蘸酱和家庭配菜。', 1),
(2, '土豆家庭装 5kg', 19.90, 130, '/uploads/images/products/potato.jpg', '耐储存，适合炖煮、炒菜和制作主食配菜。', 1),
(3, '鲜鸡蛋 30枚', 32.00, 80, '/uploads/images/products/eggs.jpg', '精选新鲜鸡蛋，早餐、烘焙和家常菜都适用。', 1),
(3, '鸡胸肉 1kg', 28.80, 75, '/uploads/images/products/chicken-breast.jpg', '低脂高蛋白，适合健身餐、轻食和家常炒菜。', 1),
(3, '纯牛奶 12盒', 49.90, 65, '/uploads/images/products/milk.jpg', '家庭早餐常备，口感醇香，补充日常营养。', 1),
(3, '酸奶 8杯', 33.60, 88, '/uploads/images/products/yogurt.jpg', '口感细腻顺滑，适合饭后甜点和日常加餐。', 1),
(4, '东北大米 5kg', 45.00, 60, '/uploads/images/products/rice.jpg', '米香浓郁，颗粒饱满，适合家庭日常主食。', 1),
(4, '花生油 5L', 86.00, 55, '/uploads/images/products/peanut-oil.jpg', '香味浓郁，适合家庭煎炒烹炸等日常烹饪。', 1),
(4, '酱油 1.9L', 18.90, 90, '/uploads/images/products/soy-sauce.jpg', '家用调味基础款，适合炒菜、蘸料和炖煮调味。', 1),
(4, '面粉 5kg', 31.50, 85, '/uploads/images/products/flour.jpg', '适合制作面条、馒头、包子和家庭烘焙。', 1);

INSERT INTO `group_buy` (`goods_id`, `group_price`, `start_time`, `end_time`, `status`) VALUES
(1, 19.90, '2026-05-20 08:00:00', '2026-06-20 22:00:00', 1),
(2, 21.90, '2026-05-20 08:00:00', '2026-06-20 22:00:00', 1),
(3, 14.90, '2026-05-20 08:00:00', '2026-06-20 22:00:00', 1),
(4, 29.90, '2026-05-20 08:00:00', '2026-06-20 22:00:00', 1),
(5, 5.90, '2026-05-20 08:00:00', '2026-06-20 22:00:00', 1),
(6, 12.90, '2026-05-20 08:00:00', '2026-06-20 22:00:00', 1),
(7, 9.90, '2026-05-20 08:00:00', '2026-06-20 22:00:00', 1),
(8, 15.90, '2026-05-20 08:00:00', '2026-06-20 22:00:00', 1),
(9, 25.90, '2026-05-20 08:00:00', '2026-06-20 22:00:00', 1),
(10, 22.90, '2026-05-20 08:00:00', '2026-06-20 22:00:00', 1),
(11, 39.90, '2026-05-20 08:00:00', '2026-06-20 22:00:00', 1),
(12, 27.90, '2026-05-20 08:00:00', '2026-06-20 22:00:00', 1),
(13, 36.90, '2026-05-20 08:00:00', '2026-06-20 22:00:00', 1),
(14, 69.90, '2026-05-20 08:00:00', '2026-06-20 22:00:00', 1),
(15, 14.90, '2026-05-20 08:00:00', '2026-06-20 22:00:00', 1),
(16, 24.90, '2026-05-20 08:00:00', '2026-06-20 22:00:00', 1);

INSERT INTO `community_info` (`title`, `content`, `img_url`, `status`) VALUES
('Weekly Group Buy Online', 'Fruit, vegetables, eggs and daily food deals are now available this week.', '/images/news-1.jpg', 1),
('Pickup Point Hours', 'Community pickup point is open from 09:00 to 20:00 every day.', '/images/news-2.jpg', 1),
('Fresh Food Notice', 'Please pick up fresh food on time after receiving the community notice.', '/images/news-1.jpg', 1),
('Weekend Family Pack', 'Rice, eggs, milk and vegetables are prepared for weekend family shopping.', '/images/news-2.jpg', 1),
('Stock Reminder', 'Popular goods are limited. Please place orders early during group buy time.', '/images/news-1.jpg', 1),
('Service Reminder', 'Bring your order number and phone number when picking up goods.', '/images/news-2.jpg', 1),
('New Goods Added', 'More fruit, vegetable, meat, milk and seasoning goods have been added.', '/images/news-1.jpg', 1),
('Community Notice', 'If there is a quality issue, contact the community manager in time.', '/images/news-2.jpg', 1);
