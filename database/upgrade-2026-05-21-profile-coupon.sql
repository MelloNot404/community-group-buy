USE `community_group_buy`;

ALTER TABLE `user`
    ADD COLUMN `address` varchar(255) DEFAULT NULL COMMENT 'default address' AFTER `phone`,
    ADD COLUMN `coupon_status` tinyint NOT NULL DEFAULT 0 COMMENT '0 not received, 1 unused, 2 used' AFTER `status`,
    ADD COLUMN `coupon_receive_time` datetime DEFAULT NULL COMMENT 'coupon receive time' AFTER `coupon_status`,
    ADD COLUMN `coupon_use_time` datetime DEFAULT NULL COMMENT 'coupon use time' AFTER `coupon_receive_time`;

ALTER TABLE `orders`
    ADD COLUMN `coupon_name` varchar(50) DEFAULT NULL COMMENT 'coupon name' AFTER `address`,
    ADD COLUMN `coupon_discount` decimal(10,2) NOT NULL DEFAULT 0.00 COMMENT 'coupon discount' AFTER `coupon_name`,
    ADD COLUMN `pay_amount` decimal(10,2) NOT NULL DEFAULT 0.00 COMMENT 'pay amount' AFTER `coupon_discount`;

UPDATE `user`
SET `address` = COALESCE(`address`, '幸福社区1号楼门口自提点'),
    `coupon_status` = COALESCE(`coupon_status`, 0)
WHERE `role` = 0;
