USE `community_group_buy`;

-- Safe append/update script for an old demo database.
-- It can be executed more than once. Existing base products are localized first,
-- then missing products and group-buy rows are inserted.

UPDATE `goods`
SET `name` = '红富士苹果 5斤',
    `img_url` = '/uploads/images/products/fuji-apple.jpg',
    `description` = '果肉脆甜多汁，适合家庭分享和日常补充水果。'
WHERE `id` = 1 OR `name` IN ('Fuji Apple 5kg', '红富士苹果 5斤');

UPDATE `goods`
SET `name` = '上海青 2斤',
    `img_url` = '/uploads/images/products/shanghai-greens.jpg',
    `description` = '当日新鲜采摘，口感清爽鲜嫩，适合清炒或做汤。'
WHERE `id` = 2 OR `name` IN ('Shanghai Greens 2kg', '上海青 2斤');

UPDATE `goods`
SET `name` = '鲜鸡蛋 30枚',
    `img_url` = '/uploads/images/products/eggs.jpg',
    `description` = '精选新鲜鸡蛋，早餐、烘焙和家常菜都适用。'
WHERE `id` = 3 OR `name` IN ('Fresh Eggs 30pcs', '鲜鸡蛋 30枚');

UPDATE `goods`
SET `name` = '东北大米 5kg',
    `img_url` = '/uploads/images/products/rice.jpg',
    `description` = '米香浓郁，颗粒饱满，适合家庭日常主食。'
WHERE `id` = 4 OR `name` IN ('Northeast Rice 5kg', '东北大米 5kg');

INSERT INTO `goods` (`type_id`, `name`, `price`, `stock`, `img_url`, `description`, `status`)
SELECT 1, '甜橙 3kg', 26.80, 90, '/uploads/images/products/orange.jpg', '时令甜橙，果汁充足，酸甜适中，适合全家食用。', 1
WHERE NOT EXISTS (SELECT 1 FROM `goods` WHERE `name` IN ('甜橙 3kg', 'Sweet Orange 3kg'));

INSERT INTO `goods` (`type_id`, `name`, `price`, `stock`, `img_url`, `description`, `status`)
SELECT 1, '香蕉组合 2.5kg', 18.60, 110, '/uploads/images/products/banana.jpg', '软糯香甜，适合早餐、加餐和儿童水果补充。', 1
WHERE NOT EXISTS (SELECT 1 FROM `goods` WHERE `name` IN ('香蕉组合 2.5kg', 'Banana Bundle 2.5kg'));

INSERT INTO `goods` (`type_id`, `name`, `price`, `stock`, `img_url`, `description`, `status`)
SELECT 1, '无籽葡萄 2kg', 35.90, 70, '/uploads/images/products/grape.jpg', '颗粒饱满，入口清甜，清洗后即可食用。', 1
WHERE NOT EXISTS (SELECT 1 FROM `goods` WHERE `name` IN ('无籽葡萄 2kg', 'Seedless Grape 2kg'));

INSERT INTO `goods` (`type_id`, `name`, `price`, `stock`, `img_url`, `description`, `status`)
SELECT 2, '番茄篮 2.5kg', 16.90, 95, '/uploads/images/products/tomato.jpg', '酸甜多汁，适合炒菜、煲汤和凉拌。', 1
WHERE NOT EXISTS (SELECT 1 FROM `goods` WHERE `name` IN ('番茄篮 2.5kg', 'Tomato Basket 2.5kg'));

INSERT INTO `goods` (`type_id`, `name`, `price`, `stock`, `img_url`, `description`, `status`)
SELECT 2, '黄瓜 2kg', 12.80, 100, '/uploads/images/products/cucumber.jpg', '清脆爽口，适合凉拌、蘸酱和家庭配菜。', 1
WHERE NOT EXISTS (SELECT 1 FROM `goods` WHERE `name` IN ('黄瓜 2kg', 'Cucumber Pack 2kg'));

INSERT INTO `goods` (`type_id`, `name`, `price`, `stock`, `img_url`, `description`, `status`)
SELECT 2, '土豆家庭装 5kg', 19.90, 130, '/uploads/images/products/potato.jpg', '耐储存，适合炖煮、炒菜和制作主食配菜。', 1
WHERE NOT EXISTS (SELECT 1 FROM `goods` WHERE `name` IN ('土豆家庭装 5kg', 'Potato Family Pack 5kg'));

INSERT INTO `goods` (`type_id`, `name`, `price`, `stock`, `img_url`, `description`, `status`)
SELECT 3, '鸡胸肉 1kg', 28.80, 75, '/uploads/images/products/chicken-breast.jpg', '低脂高蛋白，适合健身餐、轻食和家常炒菜。', 1
WHERE NOT EXISTS (SELECT 1 FROM `goods` WHERE `name` IN ('鸡胸肉 1kg', 'Chicken Breast 1kg'));

INSERT INTO `goods` (`type_id`, `name`, `price`, `stock`, `img_url`, `description`, `status`)
SELECT 3, '纯牛奶 12盒', 49.90, 65, '/uploads/images/products/milk.jpg', '家庭早餐常备，口感醇香，补充日常营养。', 1
WHERE NOT EXISTS (SELECT 1 FROM `goods` WHERE `name` IN ('纯牛奶 12盒', 'Pure Milk 12 Boxes'));

INSERT INTO `goods` (`type_id`, `name`, `price`, `stock`, `img_url`, `description`, `status`)
SELECT 3, '酸奶 8杯', 33.60, 88, '/uploads/images/products/yogurt.jpg', '口感细腻顺滑，适合饭后甜点和日常加餐。', 1
WHERE NOT EXISTS (SELECT 1 FROM `goods` WHERE `name` IN ('酸奶 8杯', 'Yogurt 8 Cups'));

INSERT INTO `goods` (`type_id`, `name`, `price`, `stock`, `img_url`, `description`, `status`)
SELECT 4, '花生油 5L', 86.00, 55, '/uploads/images/products/peanut-oil.jpg', '香味浓郁，适合家庭煎炒烹炸等日常烹饪。', 1
WHERE NOT EXISTS (SELECT 1 FROM `goods` WHERE `name` IN ('花生油 5L', 'Peanut Oil 5L'));

INSERT INTO `goods` (`type_id`, `name`, `price`, `stock`, `img_url`, `description`, `status`)
SELECT 4, '酱油 1.9L', 18.90, 90, '/uploads/images/products/soy-sauce.jpg', '家用调味基础款，适合炒菜、蘸料和炖煮调味。', 1
WHERE NOT EXISTS (SELECT 1 FROM `goods` WHERE `name` IN ('酱油 1.9L', 'Soy Sauce 1.9L'));

INSERT INTO `goods` (`type_id`, `name`, `price`, `stock`, `img_url`, `description`, `status`)
SELECT 4, '面粉 5kg', 31.50, 85, '/uploads/images/products/flour.jpg', '适合制作面条、馒头、包子和家庭烘焙。', 1
WHERE NOT EXISTS (SELECT 1 FROM `goods` WHERE `name` IN ('面粉 5kg', 'Flour 5kg'));

UPDATE `goods` SET
    `name` = CASE `name`
        WHEN 'Sweet Orange 3kg' THEN '甜橙 3kg'
        WHEN 'Banana Bundle 2.5kg' THEN '香蕉组合 2.5kg'
        WHEN 'Seedless Grape 2kg' THEN '无籽葡萄 2kg'
        WHEN 'Tomato Basket 2.5kg' THEN '番茄篮 2.5kg'
        WHEN 'Cucumber Pack 2kg' THEN '黄瓜 2kg'
        WHEN 'Potato Family Pack 5kg' THEN '土豆家庭装 5kg'
        WHEN 'Chicken Breast 1kg' THEN '鸡胸肉 1kg'
        WHEN 'Pure Milk 12 Boxes' THEN '纯牛奶 12盒'
        WHEN 'Yogurt 8 Cups' THEN '酸奶 8杯'
        WHEN 'Peanut Oil 5L' THEN '花生油 5L'
        WHEN 'Soy Sauce 1.9L' THEN '酱油 1.9L'
        WHEN 'Flour 5kg' THEN '面粉 5kg'
        ELSE `name`
    END,
    `img_url` = CASE `name`
        WHEN 'Sweet Orange 3kg' THEN '/uploads/images/products/orange.jpg'
        WHEN 'Banana Bundle 2.5kg' THEN '/uploads/images/products/banana.jpg'
        WHEN 'Seedless Grape 2kg' THEN '/uploads/images/products/grape.jpg'
        WHEN 'Tomato Basket 2.5kg' THEN '/uploads/images/products/tomato.jpg'
        WHEN 'Cucumber Pack 2kg' THEN '/uploads/images/products/cucumber.jpg'
        WHEN 'Potato Family Pack 5kg' THEN '/uploads/images/products/potato.jpg'
        WHEN 'Chicken Breast 1kg' THEN '/uploads/images/products/chicken-breast.jpg'
        WHEN 'Pure Milk 12 Boxes' THEN '/uploads/images/products/milk.jpg'
        WHEN 'Yogurt 8 Cups' THEN '/uploads/images/products/yogurt.jpg'
        WHEN 'Peanut Oil 5L' THEN '/uploads/images/products/peanut-oil.jpg'
        WHEN 'Soy Sauce 1.9L' THEN '/uploads/images/products/soy-sauce.jpg'
        WHEN 'Flour 5kg' THEN '/uploads/images/products/flour.jpg'
        ELSE `img_url`
    END
WHERE `name` IN (
    'Sweet Orange 3kg', 'Banana Bundle 2.5kg', 'Seedless Grape 2kg',
    'Tomato Basket 2.5kg', 'Cucumber Pack 2kg', 'Potato Family Pack 5kg',
    'Chicken Breast 1kg', 'Pure Milk 12 Boxes', 'Yogurt 8 Cups',
    'Peanut Oil 5L', 'Soy Sauce 1.9L', 'Flour 5kg'
);

UPDATE `goods` SET `img_url` = '/uploads/images/products/orange.jpg', `description` = '时令甜橙，果汁充足，酸甜适中，适合全家食用。' WHERE `name` = '甜橙 3kg';
UPDATE `goods` SET `img_url` = '/uploads/images/products/banana.jpg', `description` = '软糯香甜，适合早餐、加餐和儿童水果补充。' WHERE `name` = '香蕉组合 2.5kg';
UPDATE `goods` SET `img_url` = '/uploads/images/products/grape.jpg', `description` = '颗粒饱满，入口清甜，清洗后即可食用。' WHERE `name` = '无籽葡萄 2kg';
UPDATE `goods` SET `img_url` = '/uploads/images/products/tomato.jpg', `description` = '酸甜多汁，适合炒菜、煲汤和凉拌。' WHERE `name` = '番茄篮 2.5kg';
UPDATE `goods` SET `img_url` = '/uploads/images/products/cucumber.jpg', `description` = '清脆爽口，适合凉拌、蘸酱和家庭配菜。' WHERE `name` = '黄瓜 2kg';
UPDATE `goods` SET `img_url` = '/uploads/images/products/potato.jpg', `description` = '耐储存，适合炖煮、炒菜和制作主食配菜。' WHERE `name` = '土豆家庭装 5kg';
UPDATE `goods` SET `img_url` = '/uploads/images/products/chicken-breast.jpg', `description` = '低脂高蛋白，适合健身餐、轻食和家常炒菜。' WHERE `name` = '鸡胸肉 1kg';
UPDATE `goods` SET `img_url` = '/uploads/images/products/milk.jpg', `description` = '家庭早餐常备，口感醇香，补充日常营养。' WHERE `name` = '纯牛奶 12盒';
UPDATE `goods` SET `img_url` = '/uploads/images/products/yogurt.jpg', `description` = '口感细腻顺滑，适合饭后甜点和日常加餐。' WHERE `name` = '酸奶 8杯';
UPDATE `goods` SET `img_url` = '/uploads/images/products/peanut-oil.jpg', `description` = '香味浓郁，适合家庭煎炒烹炸等日常烹饪。' WHERE `name` = '花生油 5L';
UPDATE `goods` SET `img_url` = '/uploads/images/products/soy-sauce.jpg', `description` = '家用调味基础款，适合炒菜、蘸料和炖煮调味。' WHERE `name` = '酱油 1.9L';
UPDATE `goods` SET `img_url` = '/uploads/images/products/flour.jpg', `description` = '适合制作面条、馒头、包子和家庭烘焙。' WHERE `name` = '面粉 5kg';

INSERT INTO `group_buy` (`goods_id`, `group_price`, `start_time`, `end_time`, `status`)
SELECT `id`, 36.90, '2026-05-20 08:00:00', '2026-06-20 22:00:00', 1 FROM `goods`
WHERE `name` = '东北大米 5kg'
  AND NOT EXISTS (SELECT 1 FROM `group_buy` WHERE `goods_id` = `goods`.`id`);

INSERT INTO `group_buy` (`goods_id`, `group_price`, `start_time`, `end_time`, `status`)
SELECT `id`, 21.90, '2026-05-20 08:00:00', '2026-06-20 22:00:00', 1 FROM `goods`
WHERE `name` = '甜橙 3kg'
  AND NOT EXISTS (SELECT 1 FROM `group_buy` WHERE `goods_id` = `goods`.`id`);

INSERT INTO `group_buy` (`goods_id`, `group_price`, `start_time`, `end_time`, `status`)
SELECT `id`, 14.90, '2026-05-20 08:00:00', '2026-06-20 22:00:00', 1 FROM `goods`
WHERE `name` = '香蕉组合 2.5kg'
  AND NOT EXISTS (SELECT 1 FROM `group_buy` WHERE `goods_id` = `goods`.`id`);

INSERT INTO `group_buy` (`goods_id`, `group_price`, `start_time`, `end_time`, `status`)
SELECT `id`, 29.90, '2026-05-20 08:00:00', '2026-06-20 22:00:00', 1 FROM `goods`
WHERE `name` = '无籽葡萄 2kg'
  AND NOT EXISTS (SELECT 1 FROM `group_buy` WHERE `goods_id` = `goods`.`id`);

INSERT INTO `group_buy` (`goods_id`, `group_price`, `start_time`, `end_time`, `status`)
SELECT `id`, 12.90, '2026-05-20 08:00:00', '2026-06-20 22:00:00', 1 FROM `goods`
WHERE `name` = '番茄篮 2.5kg'
  AND NOT EXISTS (SELECT 1 FROM `group_buy` WHERE `goods_id` = `goods`.`id`);

INSERT INTO `group_buy` (`goods_id`, `group_price`, `start_time`, `end_time`, `status`)
SELECT `id`, 9.90, '2026-05-20 08:00:00', '2026-06-20 22:00:00', 1 FROM `goods`
WHERE `name` = '黄瓜 2kg'
  AND NOT EXISTS (SELECT 1 FROM `group_buy` WHERE `goods_id` = `goods`.`id`);

INSERT INTO `group_buy` (`goods_id`, `group_price`, `start_time`, `end_time`, `status`)
SELECT `id`, 15.90, '2026-05-20 08:00:00', '2026-06-20 22:00:00', 1 FROM `goods`
WHERE `name` = '土豆家庭装 5kg'
  AND NOT EXISTS (SELECT 1 FROM `group_buy` WHERE `goods_id` = `goods`.`id`);

INSERT INTO `group_buy` (`goods_id`, `group_price`, `start_time`, `end_time`, `status`)
SELECT `id`, 22.90, '2026-05-20 08:00:00', '2026-06-20 22:00:00', 1 FROM `goods`
WHERE `name` = '鸡胸肉 1kg'
  AND NOT EXISTS (SELECT 1 FROM `group_buy` WHERE `goods_id` = `goods`.`id`);

INSERT INTO `group_buy` (`goods_id`, `group_price`, `start_time`, `end_time`, `status`)
SELECT `id`, 39.90, '2026-05-20 08:00:00', '2026-06-20 22:00:00', 1 FROM `goods`
WHERE `name` = '纯牛奶 12盒'
  AND NOT EXISTS (SELECT 1 FROM `group_buy` WHERE `goods_id` = `goods`.`id`);

INSERT INTO `group_buy` (`goods_id`, `group_price`, `start_time`, `end_time`, `status`)
SELECT `id`, 27.90, '2026-05-20 08:00:00', '2026-06-20 22:00:00', 1 FROM `goods`
WHERE `name` = '酸奶 8杯'
  AND NOT EXISTS (SELECT 1 FROM `group_buy` WHERE `goods_id` = `goods`.`id`);

INSERT INTO `group_buy` (`goods_id`, `group_price`, `start_time`, `end_time`, `status`)
SELECT `id`, 69.90, '2026-05-20 08:00:00', '2026-06-20 22:00:00', 1 FROM `goods`
WHERE `name` = '花生油 5L'
  AND NOT EXISTS (SELECT 1 FROM `group_buy` WHERE `goods_id` = `goods`.`id`);

INSERT INTO `group_buy` (`goods_id`, `group_price`, `start_time`, `end_time`, `status`)
SELECT `id`, 14.90, '2026-05-20 08:00:00', '2026-06-20 22:00:00', 1 FROM `goods`
WHERE `name` = '酱油 1.9L'
  AND NOT EXISTS (SELECT 1 FROM `group_buy` WHERE `goods_id` = `goods`.`id`);

INSERT INTO `group_buy` (`goods_id`, `group_price`, `start_time`, `end_time`, `status`)
SELECT `id`, 24.90, '2026-05-20 08:00:00', '2026-06-20 22:00:00', 1 FROM `goods`
WHERE `name` = '面粉 5kg'
  AND NOT EXISTS (SELECT 1 FROM `group_buy` WHERE `goods_id` = `goods`.`id`);
