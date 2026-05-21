package com.example.groupbuy.config;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class DatabaseSchemaInitializer implements ApplicationRunner {
    private final JdbcTemplate jdbcTemplate;

    public DatabaseSchemaInitializer(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void run(ApplicationArguments args) {
        ensureColumn("user", "address",
                "ALTER TABLE `user` ADD COLUMN `address` varchar(255) DEFAULT NULL COMMENT 'default address' AFTER `phone`");
        ensureColumn("user", "coupon_status",
                "ALTER TABLE `user` ADD COLUMN `coupon_status` tinyint NOT NULL DEFAULT 0 COMMENT '0 not received, 1 unused, 2 used' AFTER `status`");
        ensureColumn("user", "coupon_receive_time",
                "ALTER TABLE `user` ADD COLUMN `coupon_receive_time` datetime DEFAULT NULL COMMENT 'coupon receive time' AFTER `coupon_status`");
        ensureColumn("user", "coupon_use_time",
                "ALTER TABLE `user` ADD COLUMN `coupon_use_time` datetime DEFAULT NULL COMMENT 'coupon use time' AFTER `coupon_receive_time`");
        ensureColumn("orders", "coupon_name",
                "ALTER TABLE `orders` ADD COLUMN `coupon_name` varchar(50) DEFAULT NULL COMMENT 'coupon name' AFTER `address`");
        ensureColumn("orders", "coupon_discount",
                "ALTER TABLE `orders` ADD COLUMN `coupon_discount` decimal(10,2) NOT NULL DEFAULT 0.00 COMMENT 'coupon discount' AFTER `coupon_name`");
        ensureColumn("orders", "pay_amount",
                "ALTER TABLE `orders` ADD COLUMN `pay_amount` decimal(10,2) NOT NULL DEFAULT 0.00 COMMENT 'pay amount' AFTER `coupon_discount`");
    }

    private void ensureColumn(String tableName, String columnName, String alterSql) {
        Integer count = jdbcTemplate.queryForObject(
                """
                        SELECT COUNT(*)
                        FROM information_schema.COLUMNS
                        WHERE TABLE_SCHEMA = DATABASE()
                          AND TABLE_NAME = ?
                          AND COLUMN_NAME = ?
                        """,
                Integer.class,
                tableName,
                columnName
        );
        if (count == null || count == 0) {
            jdbcTemplate.execute(alterSql);
        }
    }
}
