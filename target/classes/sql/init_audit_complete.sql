-- ========================================
-- PetBoard 数据库初始化脚本 - 审核清单版
-- 数据库：pet_board
-- 创建日期：2026-04-21
-- 要求覆盖：
-- - 表结构与实体类 100% 匹配（字段名/类型/顺序）
-- - 每表至少 15 行数据
-- - 同类型功能至少 4 行演示（状态/枚举覆盖）
-- - 外键关系正确，脚本可直接运行不报错
-- ========================================

SET NAMES utf8mb4;
SET
FOREIGN_KEY_CHECKS = 0;

CREATE
DATABASE IF NOT EXISTS `pet_board`
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;
USE
`pet_board`;

-- ========================================
-- 0. 清理旧表（忽略外键）
-- ========================================
DROP TABLE IF EXISTS `emergency_work_order`;
DROP TABLE IF EXISTS `chat_message`;
DROP TABLE IF EXISTS `review`;
DROP TABLE IF EXISTS `board`;
DROP TABLE IF EXISTS `bathing_record`;
DROP TABLE IF EXISTS `health_check_log`;
DROP TABLE IF EXISTS `feeding_record`;
DROP TABLE IF EXISTS `extra_charge`;
DROP TABLE IF EXISTS `boarding_order`;
DROP TABLE IF EXISTS `service_item`;
DROP TABLE IF EXISTS `pricing_rule`;
DROP TABLE IF EXISTS `cage`;
DROP TABLE IF EXISTS `employee`;
DROP TABLE IF EXISTS `merchant`;
DROP TABLE IF EXISTS `pet`;
DROP TABLE IF EXISTS `user`;

-- ========================================
-- 1. 用户表 user （对应实体：User）
-- 字段顺序：id, username, password, phone, email, avatar, role, status, create_time, update_time
-- ========================================
CREATE TABLE `user`
(
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `username`    VARCHAR(50)  NOT NULL COMMENT '用户名',
    `password`    VARCHAR(255) NOT NULL COMMENT '密码（BCrypt加密）',
    `phone`       VARCHAR(20)           DEFAULT NULL COMMENT '手机号',
    `email`       VARCHAR(100)          DEFAULT NULL COMMENT '邮箱',
    `avatar`      VARCHAR(500)          DEFAULT NULL COMMENT '头像URL',
    `role`        TINYINT      NOT NULL DEFAULT 0 COMMENT '角色：0-普通用户，1-商家，2-管理员',
    `status`      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态：0-禁用，1-正常',
    `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`),
    KEY           `idx_phone` (`phone`),
    KEY           `idx_role` (`role`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- ========================================
-- 2. 宠物表 pet （对应实体：Pet）
-- 字段顺序：id, user_id, name, type, breed, age, gender, weight, description, neutered, vaccination, images, status, create_time, update_time
-- ========================================
CREATE TABLE `pet`
(
    `id`          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    `user_id`     BIGINT      NOT NULL COMMENT '所属用户ID',
    `name`        VARCHAR(50) NOT NULL COMMENT '宠物名称',
    `type`        TINYINT     NOT NULL COMMENT '宠物类型：1-猫，2-狗，3-其他',
    `breed`       VARCHAR(50)          DEFAULT NULL COMMENT '品种',
    `age` DOUBLE DEFAULT NULL COMMENT '年龄（岁）',
    `gender`      TINYINT              DEFAULT NULL COMMENT '性别：0-母，1-公',
    `weight` DOUBLE DEFAULT NULL COMMENT '体重（kg）',
    `description` TEXT                 DEFAULT NULL COMMENT '性格描述',
    `neutered`    TINYINT              DEFAULT 0 COMMENT '是否绝育：0-否，1-是',
    `vaccination` VARCHAR(200)         DEFAULT NULL COMMENT '疫苗接种情况',
    `images`      VARCHAR(1000)        DEFAULT NULL COMMENT '宠物照片URL（逗号分隔）',
    `status`      TINYINT     NOT NULL DEFAULT 1 COMMENT '状态：0-禁用，1-正常',
    `create_time` DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY           `idx_user_id` (`user_id`),
    CONSTRAINT `fk_pet_user_id` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`)
        ON UPDATE RESTRICT ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='宠物表';

-- ========================================
-- 3. 商家表 merchant （对应实体：Merchant）
-- 字段顺序：id, user_id, shop_name, description, license_number, address, province, city, district, phone, images,
--          service_types, capacity, price, rating, review_count, audit_status, audit_remark, business_status,
--          latitude, longitude, create_time, update_time
-- ========================================
CREATE TABLE `merchant`
(
    `id`              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `user_id`         BIGINT       NOT NULL COMMENT '关联用户ID',
    `shop_name`       VARCHAR(100) NOT NULL COMMENT '店铺名称',
    `description`     TEXT                  DEFAULT NULL COMMENT '店铺简介',
    `license_number`  VARCHAR(100)          DEFAULT NULL COMMENT '营业执照编号',
    `address`         VARCHAR(200)          DEFAULT NULL COMMENT '店铺地址',
    `province`        VARCHAR(50)           DEFAULT NULL COMMENT '省份',
    `city`            VARCHAR(50)           DEFAULT NULL COMMENT '城市',
    `district`        VARCHAR(50)           DEFAULT NULL COMMENT '区县',
    `phone`           VARCHAR(20)           DEFAULT NULL COMMENT '联系电话',
    `images`          VARCHAR(1000)         DEFAULT NULL COMMENT '店铺图片URL（逗号分隔）',
    `service_types`   TINYINT               DEFAULT NULL COMMENT '服务能力类型：1-猫寄养，2-狗寄养，3-全部',
    `capacity`        INT                   DEFAULT NULL COMMENT '容纳数量',
    `price` DOUBLE DEFAULT NULL COMMENT '价格（元/天）',
    `rating` DOUBLE DEFAULT 0.00 COMMENT '评分',
    `review_count`    INT                   DEFAULT 0 COMMENT '评价数量',
    `audit_status`    TINYINT      NOT NULL DEFAULT 0 COMMENT '审核状态：0-待审核，1-已通过，2-已拒绝',
    `audit_remark`    VARCHAR(500)          DEFAULT NULL COMMENT '审核备注',
    `business_status` TINYINT      NOT NULL DEFAULT 1 COMMENT '营业状态：0-停业，1-营业',
    `latitude` DOUBLE DEFAULT NULL COMMENT '纬度',
    `longitude` DOUBLE DEFAULT NULL COMMENT '经度',
    `create_time`     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_id` (`user_id`),
    KEY               `idx_audit_status` (`audit_status`),
    KEY               `idx_location` (`longitude`, `latitude`),
    CONSTRAINT `fk_merchant_user_id` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`)
        ON UPDATE RESTRICT ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商家表';

-- ========================================
-- 4. 员工表 employee （对应实体：Employee）
-- 字段顺序：id, merchant_id, name, phone, id_card, position, current_load, max_load, status, hire_date, create_time, update_time
-- ========================================
CREATE TABLE `employee`
(
    `id`           BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    `merchant_id`  BIGINT      NOT NULL COMMENT '所属商家ID',
    `name`         VARCHAR(50) NOT NULL COMMENT '员工姓名',
    `phone`        VARCHAR(20)          DEFAULT NULL COMMENT '手机号',
    `id_card`      VARCHAR(50)          DEFAULT NULL COMMENT '身份证号',
    `position`     TINYINT     NOT NULL COMMENT '职位：1-店长，2-护理员，3-清洁员，4-其他',
    `current_load` INT         NOT NULL DEFAULT 0 COMMENT '当前负载订单数',
    `max_load`     INT         NOT NULL DEFAULT 10 COMMENT '最大负载订单数',
    `status`       TINYINT     NOT NULL DEFAULT 1 COMMENT '状态：0-离职，1-在职',
    `hire_date`    DATETIME             DEFAULT NULL COMMENT '入职日期',
    `create_time`  DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`  DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY            `idx_employee_merchant_id` (`merchant_id`),
    CONSTRAINT `fk_employee_merchant_id` FOREIGN KEY (`merchant_id`) REFERENCES `merchant` (`id`)
        ON UPDATE RESTRICT ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='员工表';

-- ========================================
-- 5. 笼舍配置表 cage （对应实体：Cage）
-- 字段顺序：id, merchant_id, cage_name, cage_type, total_count, available_count, base_price, description, images, status, create_time, update_time
-- ========================================
CREATE TABLE `cage`
(
    `id`              BIGINT         NOT NULL AUTO_INCREMENT COMMENT '主键',
    `merchant_id`     BIGINT         NOT NULL COMMENT '商家ID',
    `cage_name`       VARCHAR(100)   NOT NULL COMMENT '笼舍名称',
    `cage_type`       TINYINT        NOT NULL COMMENT '笼舍类型：1-猫笼，2-狗笼（小型），3-狗笼（中型），4-狗笼（大型），5-豪华套房',
    `total_count`     INT            NOT NULL COMMENT '总数量',
    `available_count` INT            NOT NULL COMMENT '可用数量',
    `base_price`      DECIMAL(10, 2) NOT NULL COMMENT '基础价格（元/天）',
    `description`     TEXT                    DEFAULT NULL COMMENT '笼舍描述',
    `images`          VARCHAR(1000)           DEFAULT NULL COMMENT '笼舍图片',
    `status`          TINYINT        NOT NULL DEFAULT 1 COMMENT '状态：0-停用，1-启用',
    `create_time`     DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`     DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY               `idx_cage_merchant_id` (`merchant_id`),
    CONSTRAINT `fk_cage_merchant_id` FOREIGN KEY (`merchant_id`) REFERENCES `merchant` (`id`)
        ON UPDATE RESTRICT ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='笼舍配置表';

-- ========================================
-- 6. 定价规则表 pricing_rule （对应实体：PricingRule）
-- 字段顺序：id, rule_name, rule_type, start_date, end_date, coefficient, description, status, create_time, update_time
-- ========================================
CREATE TABLE `pricing_rule`
(
    `id`          BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
    `rule_name`   VARCHAR(100)  NOT NULL COMMENT '规则名称',
    `rule_type`   TINYINT       NOT NULL COMMENT '规则类型：1-节假日溢价，2-长期折扣，3-会员折扣',
    `start_date`  DATE                   DEFAULT NULL COMMENT '开始日期',
    `end_date`    DATE                   DEFAULT NULL COMMENT '结束日期',
    `coefficient` DECIMAL(5, 2) NOT NULL COMMENT '系数（如1.5表示1.5倍）',
    `description` VARCHAR(500)           DEFAULT NULL COMMENT '规则说明',
    `status`      TINYINT       NOT NULL DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    `create_time` DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY           `idx_pricing_rule_type` (`rule_type`),
    KEY           `idx_pricing_rule_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='定价规则表';

-- ========================================
-- 7. 服务项目表 service_item （对应实体：ServiceItem）
-- 字段顺序：id, merchant_id, service_name, service_type, price, description, status, create_time, update_time
-- ========================================
CREATE TABLE `service_item`
(
    `id`           BIGINT         NOT NULL AUTO_INCREMENT COMMENT '主键',
    `merchant_id`  BIGINT         NOT NULL COMMENT '商家ID',
    `service_name` VARCHAR(100)   NOT NULL COMMENT '服务名称',
    `service_type` VARCHAR(50)    NOT NULL COMMENT '服务类型：寄养、接送、美容',
    `price`        DECIMAL(10, 2) NOT NULL COMMENT '价格（元）',
    `description`  TEXT                    DEFAULT NULL COMMENT '服务描述',
    `status`       TINYINT        NOT NULL DEFAULT 1 COMMENT '状态：0-下架，1-上架',
    `create_time`  DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`  DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY            `idx_service_item_merchant_id` (`merchant_id`),
    KEY            `idx_service_item_status` (`status`),
    CONSTRAINT `fk_service_item_merchant_id` FOREIGN KEY (`merchant_id`) REFERENCES `merchant` (`id`)
        ON UPDATE RESTRICT ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='服务项目表';

-- ========================================
-- 8. 寄养订单表 boarding_order （对应实体：BoardingOrder）
-- 字段顺序：id, order_no, user_id, merchant_id, pet_id, cage_id, start_time, end_time, total_price, status,
--          agreement_signed, insurance_purchased, insurance_policy_no, remark, create_time, update_time
-- ========================================
CREATE TABLE `boarding_order`
(
    `id`                  BIGINT         NOT NULL COMMENT '主键（雪花算法）',
    `order_no`            VARCHAR(50)    NOT NULL COMMENT '订单编号（展示用）',
    `user_id`             BIGINT         NOT NULL COMMENT '下单用户ID',
    `merchant_id`         BIGINT         NOT NULL COMMENT '接单商家ID',
    `pet_id`              BIGINT         NOT NULL COMMENT '关联宠物ID',
    `cage_id`             BIGINT                  DEFAULT NULL COMMENT '分配笼舍ID',
    `start_time`          DATETIME       NOT NULL COMMENT '寄养开始时间',
    `end_time`            DATETIME       NOT NULL COMMENT '寄养结束时间',
    `total_price`         DECIMAL(10, 2) NOT NULL COMMENT '订单总价（元）',
    `status`              TINYINT        NOT NULL DEFAULT 0 COMMENT '订单状态：0-待接单，1-已接单，2-进行中，3-已完成，4-已取消',
    `agreement_signed`    TINYINT                 DEFAULT 0 COMMENT '协议是否已签署：0-否，1-是',
    `insurance_purchased` TINYINT                 DEFAULT 0 COMMENT '保险是否已购买：0-否，1-是',
    `insurance_policy_no` VARCHAR(100)            DEFAULT NULL COMMENT '保险单号',
    `remark`              VARCHAR(500)            DEFAULT NULL COMMENT '备注',
    `create_time`         DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`         DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_boarding_order_no` (`order_no`),
    KEY                   `idx_boarding_order_user_id` (`user_id`),
    KEY                   `idx_boarding_order_merchant_id` (`merchant_id`),
    KEY                   `idx_boarding_order_pet_id` (`pet_id`),
    KEY                   `idx_boarding_order_cage_id` (`cage_id`),
    KEY                   `idx_boarding_order_status` (`status`),
    KEY                   `idx_boarding_order_create_time` (`create_time`),
    CONSTRAINT `fk_boarding_order_user_id` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`)
        ON UPDATE RESTRICT ON DELETE RESTRICT,
    CONSTRAINT `fk_boarding_order_merchant_id` FOREIGN KEY (`merchant_id`) REFERENCES `merchant` (`id`)
        ON UPDATE RESTRICT ON DELETE RESTRICT,
    CONSTRAINT `fk_boarding_order_pet_id` FOREIGN KEY (`pet_id`) REFERENCES `pet` (`id`)
        ON UPDATE RESTRICT ON DELETE RESTRICT,
    CONSTRAINT `fk_boarding_order_cage_id` FOREIGN KEY (`cage_id`) REFERENCES `cage` (`id`)
        ON UPDATE RESTRICT ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='寄养订单表';

-- ========================================
-- 9. 额外费用表 extra_charge （对应实体：ExtraCharge）
-- 字段顺序：id, order_id, charge_type, amount, description, images, status, create_time, update_time
-- ========================================
CREATE TABLE `extra_charge`
(
    `id`          BIGINT         NOT NULL AUTO_INCREMENT COMMENT '主键',
    `order_id`    BIGINT         NOT NULL COMMENT '关联订单ID',
    `charge_type` TINYINT        NOT NULL COMMENT '费用类型：1-送医费用，2-额外服务，3-其他',
    `amount`      DECIMAL(10, 2) NOT NULL COMMENT '费用金额',
    `description` VARCHAR(500)   NOT NULL COMMENT '费用说明',
    `images`      VARCHAR(1000)           DEFAULT NULL COMMENT '相关凭证图片',
    `status`      TINYINT        NOT NULL DEFAULT 0 COMMENT '状态：0-待确认，1-已确认，2-已拒绝',
    `create_time` DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY           `idx_extra_charge_order_id` (`order_id`),
    CONSTRAINT `fk_extra_charge_order_id` FOREIGN KEY (`order_id`) REFERENCES `boarding_order` (`id`)
        ON UPDATE RESTRICT ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='额外费用表';

-- ========================================
-- 10. 喂养记录表 feeding_record （对应实体：FeedingRecord）
-- 字段顺序：id, order_id, meal_type, feed_time, food_amount, appetite, images, remark, create_time
-- ========================================
CREATE TABLE `feeding_record`
(
    `id`          BIGINT   NOT NULL AUTO_INCREMENT COMMENT '主键',
    `order_id`    BIGINT   NOT NULL COMMENT '关联订单ID',
    `meal_type`   TINYINT  NOT NULL COMMENT '餐次：1-早餐，2-午餐，3-晚餐',
    `feed_time`   DATETIME NOT NULL COMMENT '喂食时间',
    `food_amount` VARCHAR(50)       DEFAULT NULL COMMENT '食量描述',
    `appetite`    TINYINT           DEFAULT NULL COMMENT '食欲：1-良好，2-一般，3-较差',
    `images`      VARCHAR(1000)     DEFAULT NULL COMMENT '喂食照片',
    `remark`      VARCHAR(500)      DEFAULT NULL COMMENT '备注',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY           `idx_feeding_record_order_id` (`order_id`),
    KEY           `idx_feeding_record_feed_time` (`feed_time`),
    CONSTRAINT `fk_feeding_record_order_id` FOREIGN KEY (`order_id`) REFERENCES `boarding_order` (`id`)
        ON UPDATE RESTRICT ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='喂养记录表';

-- ========================================
-- 11. 健康检测表 health_check_log （对应实体：HealthCheckLog）
-- 字段顺序：id, order_id, check_time, temperature, spirit, stool, is_abnormal, abnormal_description, images, handler, create_time
-- ========================================
CREATE TABLE `health_check_log`
(
    `id`                   BIGINT   NOT NULL AUTO_INCREMENT COMMENT '主键',
    `order_id`             BIGINT   NOT NULL COMMENT '关联订单ID',
    `check_time`           DATETIME NOT NULL COMMENT '检测时间',
    `temperature`          DECIMAL(4, 1)     DEFAULT NULL COMMENT '体温（℃）',
    `spirit`               TINYINT           DEFAULT NULL COMMENT '精神状态：1-活跃，2-正常，3-萎靡',
    `stool`                TINYINT           DEFAULT NULL COMMENT '粪便状态：1-正常，2-稀软，3-异常',
    `is_abnormal`          TINYINT  NOT NULL DEFAULT 0 COMMENT '是否异常：0-否，1-是',
    `abnormal_description` VARCHAR(500)      DEFAULT NULL COMMENT '异常描述',
    `images`               VARCHAR(1000)     DEFAULT NULL COMMENT '检测照片',
    `handler`              VARCHAR(50)       DEFAULT NULL COMMENT '检测人',
    `create_time`          DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY                    `idx_health_check_order_id` (`order_id`),
    KEY                    `idx_health_check_is_abnormal` (`is_abnormal`),
    KEY                    `idx_health_check_time` (`check_time`),
    CONSTRAINT `fk_health_check_order_id` FOREIGN KEY (`order_id`) REFERENCES `boarding_order` (`id`)
        ON UPDATE RESTRICT ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='健康检测表';

-- ========================================
-- 12. 增值服务记录表 bathing_record （对应实体：BathingRecord）
-- 字段顺序：id, order_id, service_type, service_time, duration, description, images, handler, create_time
-- ========================================
CREATE TABLE `bathing_record`
(
    `id`           BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    `order_id`     BIGINT      NOT NULL COMMENT '关联订单ID',
    `service_type` VARCHAR(50) NOT NULL COMMENT '服务类型：洗澡/遛玩/美容/其他',
    `service_time` DATETIME    NOT NULL COMMENT '服务时间',
    `duration`     INT                  DEFAULT NULL COMMENT '服务时长（分钟）',
    `description`  VARCHAR(500)         DEFAULT NULL COMMENT '服务描述',
    `images`       VARCHAR(1000)        DEFAULT NULL COMMENT '服务照片/视频',
    `handler`      VARCHAR(50)          DEFAULT NULL COMMENT '服务人',
    `create_time`  DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY            `idx_bathing_record_order_id` (`order_id`),
    KEY            `idx_bathing_record_time` (`service_time`),
    CONSTRAINT `fk_bathing_record_order_id` FOREIGN KEY (`order_id`) REFERENCES `boarding_order` (`id`)
        ON UPDATE RESTRICT ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='增值服务记录表';

-- ========================================
-- 13. 寄养看板/帖子表 board （对应实体：Board）
-- 字段顺序：id, merchant_id, user_id, title, content, pet_type, board_type, start_date, end_date, expected_price,
--          actual_price, address, province, city, district, special_requirements, images, status, views, contacts,
--          top, audit_status, audit_remark, create_time, update_time
-- ========================================
CREATE TABLE `board`
(
    `id`                   BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `merchant_id`          BIGINT                DEFAULT NULL COMMENT '商家ID',
    `user_id`              BIGINT                DEFAULT NULL COMMENT '用户ID（普通用户发布的需求）',
    `title`                VARCHAR(200) NOT NULL COMMENT '标题',
    `content`              TEXT                  DEFAULT NULL COMMENT '内容描述',
    `pet_type`             TINYINT               DEFAULT NULL COMMENT '宠物类型：1-猫，2-狗，3-其他',
    `board_type`           TINYINT      NOT NULL COMMENT '寄养类型：0-找寄养，1-提供寄养',
    `start_date`           DATETIME              DEFAULT NULL COMMENT '需求日期（开始时间）',
    `end_date`             DATETIME              DEFAULT NULL COMMENT '需求日期（结束时间）',
    `expected_price` DOUBLE DEFAULT NULL COMMENT '期望价格（元/天）',
    `actual_price` DOUBLE DEFAULT NULL COMMENT '实际价格（元/天）',
    `address`              VARCHAR(200)          DEFAULT NULL COMMENT '需求地址',
    `province`             VARCHAR(50)           DEFAULT NULL COMMENT '省份',
    `city`                 VARCHAR(50)           DEFAULT NULL COMMENT '城市',
    `district`             VARCHAR(50)           DEFAULT NULL COMMENT '区县',
    `special_requirements` TEXT                  DEFAULT NULL COMMENT '特殊需求说明',
    `images`               VARCHAR(1000)         DEFAULT NULL COMMENT '图片URL（逗号分隔）',
    `status`               TINYINT      NOT NULL DEFAULT 1 COMMENT '状态：0-关闭，1-进行中，2-已完成',
    `views`                INT                   DEFAULT 0 COMMENT '浏览量',
    `contacts`             INT                   DEFAULT 0 COMMENT '联系次数',
    `top`                  TINYINT               DEFAULT 0 COMMENT '置顶状态：0-否，1-是',
    `audit_status`         TINYINT      NOT NULL DEFAULT 0 COMMENT '审核状态：0-待审核，1-已通过，2-已拒绝',
    `audit_remark`         VARCHAR(500)          DEFAULT NULL COMMENT '审核备注',
    `create_time`          DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`          DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY                    `idx_board_merchant_id` (`merchant_id`),
    KEY                    `idx_board_user_id` (`user_id`),
    KEY                    `idx_board_type` (`board_type`),
    KEY                    `idx_board_status` (`status`),
    KEY                    `idx_board_audit_status` (`audit_status`),
    CONSTRAINT `fk_board_merchant_id` FOREIGN KEY (`merchant_id`) REFERENCES `merchant` (`id`)
        ON UPDATE RESTRICT ON DELETE SET NULL,
    CONSTRAINT `fk_board_user_id` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`)
        ON UPDATE RESTRICT ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='寄养服务看板/帖子表';

-- ========================================
-- 14. 评价表 review （对应实体：Review）
-- 字段顺序：id, order_id, user_id, merchant_id, overall_rating, service_attitude, environment_hygiene, pet_status,
--          is_anonymous, content, images, reply, create_time, reply_time
-- ========================================
CREATE TABLE `review`
(
    `id`                  BIGINT   NOT NULL COMMENT '主键（雪花算法）',
    `order_id`            BIGINT   NOT NULL COMMENT '关联订单ID',
    `user_id`             BIGINT   NOT NULL COMMENT '评价用户ID',
    `merchant_id`         BIGINT   NOT NULL COMMENT '被评价商家ID',
    `overall_rating`      TINYINT  NOT NULL COMMENT '综合评分（1-5分）',
    `service_attitude`    TINYINT           DEFAULT NULL COMMENT '服务态度评分（1-5分）',
    `environment_hygiene` TINYINT           DEFAULT NULL COMMENT '环境卫生评分（1-5分）',
    `pet_status`          TINYINT           DEFAULT NULL COMMENT '宠物状态评分（1-5分）',
    `is_anonymous`        TINYINT           DEFAULT 0 COMMENT '是否匿名：0-否，1-是',
    `content`             TEXT              DEFAULT NULL COMMENT '评价内容',
    `images`              VARCHAR(1000)     DEFAULT NULL COMMENT '评价图片（多张用逗号分隔）',
    `reply`               TEXT              DEFAULT NULL COMMENT '商家回复内容',
    `create_time`         DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `reply_time`          DATETIME          DEFAULT NULL COMMENT '商家回复时间',
    PRIMARY KEY (`id`),
    KEY                   `idx_review_order_id` (`order_id`),
    KEY                   `idx_review_merchant_id` (`merchant_id`),
    KEY                   `idx_review_user_id` (`user_id`),
    CONSTRAINT `fk_review_order_id` FOREIGN KEY (`order_id`) REFERENCES `boarding_order` (`id`)
        ON UPDATE RESTRICT ON DELETE RESTRICT,
    CONSTRAINT `fk_review_user_id` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`)
        ON UPDATE RESTRICT ON DELETE RESTRICT,
    CONSTRAINT `fk_review_merchant_id` FOREIGN KEY (`merchant_id`) REFERENCES `merchant` (`id`)
        ON UPDATE RESTRICT ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='评价表';

-- ========================================
-- 15. 聊天记录表 chat_message （对应实体：ChatMessage）
-- 字段顺序：id, sender_id, receiver_id, order_id, message_type, content, is_read, send_time, read_time, create_time
-- ========================================
CREATE TABLE `chat_message`
(
    `id`           BIGINT   NOT NULL AUTO_INCREMENT COMMENT '主键',
    `sender_id`    BIGINT   NOT NULL COMMENT '发送者ID',
    `receiver_id`  BIGINT   NOT NULL COMMENT '接收者ID',
    `order_id`     BIGINT            DEFAULT NULL COMMENT '关联订单ID',
    `message_type` TINYINT  NOT NULL DEFAULT 0 COMMENT '消息类型：0-文本，1-图片，2-语音',
    `content`      TEXT     NOT NULL COMMENT '消息内容',
    `is_read`      TINYINT  NOT NULL DEFAULT 0 COMMENT '已读：0-否，1-是',
    `send_time`    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发送时间',
    `read_time`    DATETIME          DEFAULT NULL COMMENT '阅读时间',
    `create_time`  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY            `idx_chat_sender_id` (`sender_id`),
    KEY            `idx_chat_receiver_id` (`receiver_id`),
    KEY            `idx_chat_order_id` (`order_id`),
    CONSTRAINT `fk_chat_sender_id` FOREIGN KEY (`sender_id`) REFERENCES `user` (`id`)
        ON UPDATE RESTRICT ON DELETE RESTRICT,
    CONSTRAINT `fk_chat_receiver_id` FOREIGN KEY (`receiver_id`) REFERENCES `user` (`id`)
        ON UPDATE RESTRICT ON DELETE RESTRICT,
    CONSTRAINT `fk_chat_order_id` FOREIGN KEY (`order_id`) REFERENCES `boarding_order` (`id`)
        ON UPDATE RESTRICT ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='聊天记录表';

-- ========================================
-- 16. 应急工单表 emergency_work_order （对应实体：EmergencyWorkOrder）
-- 字段顺序：id, order_id, merchant_id, user_id, work_order_type, title, description, images, status,
--          handler_id, handle_result, create_time, update_time, handle_time
-- ========================================
CREATE TABLE `emergency_work_order`
(
    `id`              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `order_id`        BIGINT                DEFAULT NULL COMMENT '关联订单ID',
    `merchant_id`     BIGINT                DEFAULT NULL COMMENT '关联商家ID',
    `user_id`         BIGINT       NOT NULL COMMENT '发起人ID',
    `work_order_type` TINYINT      NOT NULL COMMENT '工单类型：1-健康异常，2-投诉，3-退款申请，4-其他',
    `title`           VARCHAR(200) NOT NULL COMMENT '工单标题',
    `description`     TEXT         NOT NULL COMMENT '详细描述',
    `images`          VARCHAR(1000)         DEFAULT NULL COMMENT '相关图片凭证',
    `status`          TINYINT      NOT NULL DEFAULT 0 COMMENT '状态：0-待处理，1-处理中，2-已解决，3-已关闭',
    `handler_id`      BIGINT                DEFAULT NULL COMMENT '处理人ID（管理员）',
    `handle_result`   TEXT                  DEFAULT NULL COMMENT '处理结果',
    `create_time`     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `handle_time`     DATETIME              DEFAULT NULL COMMENT '处理时间',
    PRIMARY KEY (`id`),
    KEY               `idx_ewo_order_id` (`order_id`),
    KEY               `idx_ewo_user_id` (`user_id`),
    KEY               `idx_ewo_status` (`status`),
    KEY               `idx_ewo_type` (`work_order_type`),
    CONSTRAINT `fk_ewo_order_id` FOREIGN KEY (`order_id`) REFERENCES `boarding_order` (`id`)
        ON UPDATE RESTRICT ON DELETE SET NULL,
    CONSTRAINT `fk_ewo_merchant_id` FOREIGN KEY (`merchant_id`) REFERENCES `merchant` (`id`)
        ON UPDATE RESTRICT ON DELETE SET NULL,
    CONSTRAINT `fk_ewo_user_id` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`)
        ON UPDATE RESTRICT ON DELETE RESTRICT,
    CONSTRAINT `fk_ewo_handler_id` FOREIGN KEY (`handler_id`) REFERENCES `user` (`id`)
        ON UPDATE RESTRICT ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='应急工单表';

SET
FOREIGN_KEY_CHECKS = 1;

-- ========================================
-- 初始化数据（每表 ≥ 15 行）
-- 说明：为了保证脚本可重复执行，插入前先清空表（按外键依赖顺序）
-- ========================================
SET
FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE `emergency_work_order`;
TRUNCATE TABLE `chat_message`;
TRUNCATE TABLE `review`;
TRUNCATE TABLE `board`;
TRUNCATE TABLE `bathing_record`;
TRUNCATE TABLE `health_check_log`;
TRUNCATE TABLE `feeding_record`;
TRUNCATE TABLE `extra_charge`;
TRUNCATE TABLE `boarding_order`;
TRUNCATE TABLE `service_item`;
TRUNCATE TABLE `pricing_rule`;
TRUNCATE TABLE `cage`;
TRUNCATE TABLE `employee`;
TRUNCATE TABLE `merchant`;
TRUNCATE TABLE `pet`;
TRUNCATE TABLE `user`;
SET
FOREIGN_KEY_CHECKS = 1;

-- 1) user：33 行（3 管理员 + 20 商家账号 + 10 普通用户），覆盖 role/status
INSERT INTO `user` (`id`, `username`, `password`, `phone`, `email`, `avatar`, `role`, `status`, `create_time`,
                    `update_time`)
VALUES (1, 'admin1', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7GAt6Z5EH', '13800000000',
        'admin1@petboard.com', NULL, 2, 1, NOW(), NOW()),
       (2, 'admin2', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7GAt6Z5EH', '13800000001',
        'admin2@petboard.com', NULL, 2, 1, NOW(), NOW()),
       (3, 'admin3', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7GAt6Z5EH', '13800000002',
        'admin3@petboard.com', NULL, 2, 1, NOW(), NOW()),
       (4, 'merchant001', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7GAt6Z5EH', '13800000003',
        'merchant001@petboard.com', NULL, 1, 1, NOW(), NOW()),
       (5, 'merchant002', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7GAt6Z5EH', '13800000004',
        'merchant002@petboard.com', NULL, 1, 1, NOW(), NOW()),
       (6, 'merchant003', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7GAt6Z5EH', '13800000005',
        'merchant003@petboard.com', NULL, 1, 1, NOW(), NOW()),
       (7, 'merchant004', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7GAt6Z5EH', '13800000006',
        'merchant004@petboard.com', NULL, 1, 1, NOW(), NOW()),
       (8, 'merchant005', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7GAt6Z5EH', '13800000007',
        'merchant005@petboard.com', NULL, 1, 1, NOW(), NOW()),
       (19, 'merchant006', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7GAt6Z5EH', '13800000020',
        'merchant006@petboard.com', NULL, 1, 1, NOW(), NOW()),
       (20, 'merchant007', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7GAt6Z5EH', '13800000021',
        'merchant007@petboard.com', NULL, 1, 1, NOW(), NOW()),
       (21, 'merchant008', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7GAt6Z5EH', '13800000022',
        'merchant008@petboard.com', NULL, 1, 1, NOW(), NOW()),
       (22, 'merchant009', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7GAt6Z5EH', '13800000023',
        'merchant009@petboard.com', NULL, 1, 1, NOW(), NOW()),
       (23, 'merchant010', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7GAt6Z5EH', '13800000024',
        'merchant010@petboard.com', NULL, 1, 1, NOW(), NOW()),
       (24, 'merchant011', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7GAt6Z5EH', '13800000025',
        'merchant011@petboard.com', NULL, 1, 1, NOW(), NOW()),
       (25, 'merchant012', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7GAt6Z5EH', '13800000026',
        'merchant012@petboard.com', NULL, 1, 1, NOW(), NOW()),
       (26, 'merchant013', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7GAt6Z5EH', '13800000027',
        'merchant013@petboard.com', NULL, 1, 1, NOW(), NOW()),
       (27, 'merchant014', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7GAt6Z5EH', '13800000028',
        'merchant014@petboard.com', NULL, 1, 1, NOW(), NOW()),
       (28, 'merchant015', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7GAt6Z5EH', '13800000029',
        'merchant015@petboard.com', NULL, 1, 1, NOW(), NOW()),
       (29, 'merchant016', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7GAt6Z5EH', '13800000030',
        'merchant016@petboard.com', NULL, 1, 1, NOW(), NOW()),
       (30, 'merchant017', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7GAt6Z5EH', '13800000031',
        'merchant017@petboard.com', NULL, 1, 1, NOW(), NOW()),
       (31, 'merchant018', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7GAt6Z5EH', '13800000032',
        'merchant018@petboard.com', NULL, 1, 1, NOW(), NOW()),
       (32, 'merchant019', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7GAt6Z5EH', '13800000033',
        'merchant019@petboard.com', NULL, 1, 1, NOW(), NOW()),
       (33, 'merchant020', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7GAt6Z5EH', '13800000034',
        'merchant020@petboard.com', NULL, 1, 1, NOW(), NOW()),
       (9, 'user001', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7GAt6Z5EH', '13800000008',
        'user001@petboard.com', NULL, 0, 1, NOW(), NOW()),
       (10, 'user002', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7GAt6Z5EH', '13800000009',
        'user002@petboard.com', NULL, 0, 1, NOW(), NOW()),
       (11, 'user003', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7GAt6Z5EH', '13800000010',
        'user003@petboard.com', NULL, 0, 1, NOW(), NOW()),
       (12, 'user004', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7GAt6Z5EH', '13800000011',
        'user004@petboard.com', NULL, 0, 1, NOW(), NOW()),
       (13, 'user005', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7GAt6Z5EH', '13800000012',
        'user005@petboard.com', NULL, 0, 1, NOW(), NOW()),
       (14, 'user006', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7GAt6Z5EH', '13800000013',
        'user006@petboard.com', NULL, 0, 1, NOW(), NOW()),
       (15, 'user007', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7GAt6Z5EH', '13800000014',
        'user007@petboard.com', NULL, 0, 1, NOW(), NOW()),
       (16, 'user008', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7GAt6Z5EH', '13800000015',
        'user008@petboard.com', NULL, 0, 1, NOW(), NOW()),
       (17, 'user009', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7GAt6Z5EH', '13800000016',
        'user009@petboard.com', NULL, 0, 0, NOW(), NOW()),
       (18, 'user010', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7GAt6Z5EH', '13800000017',
        'user010@petboard.com', NULL, 0, 1, NOW(), NOW());

-- 2) merchant：20 行，覆盖 audit_status(0/1/2) 与 business_status(0/1) 与不同城市
INSERT INTO `merchant`
(`id`, `user_id`, `shop_name`, `description`, `license_number`, `address`, `province`, `city`, `district`, `phone`,
 `images`,
 `service_types`, `capacity`, `price`, `rating`, `review_count`, `audit_status`, `audit_remark`, `business_status`,
 `latitude`, `longitude`, `create_time`, `update_time`)
VALUES (1, 4, '萌宠乐园寄养中心', '专业宠物寄养服务，24小时监控', '91320500MA1XXXXX01', '阳光路88号', '江苏省', '苏州市',
        '姑苏区', '13800000003', 'https://example.com/shop/1.jpg', 3, 50, 88.00, 4.85, 128, 1, NULL, 1, 31.299379,
        120.619585, NOW(), NOW()),
       (2, 5, '爱宠之家', '温馨舒适的寄养环境', '91320500MA1XXXXX02', '星辰大道168号', '江苏省', '苏州市', '工业园区',
        '13800000004', 'https://example.com/shop/2.jpg', 3, 40, 78.00, 4.70, 86, 1, NULL, 1, 31.312345, 120.723456,
        NOW(), NOW()),
       (3, 6, '宠物天堂', '高端宠物寄养，专业护理团队', '91310115MA1XXXXX03', '花木路66号', '上海市', '上海市',
        '浦东新区', '13800000005', 'https://example.com/shop/3.jpg', 3, 60, 98.00, 4.90, 205, 0, '待审核：补充资质照片',
        1, 31.230391, 121.473701, NOW(), NOW()),
       (4, 7, '温馨小窝', '家庭式寄养，适合怕生宠物', '91110105MA1XXXXX04', '望京路99号', '北京市', '北京市', '朝阳区',
        '13800000006', 'https://example.com/shop/4.jpg', 3, 35, 85.00, 4.60, 64, 1, NULL, 1, 39.993135, 116.474275,
        NOW(), NOW()),
       (5, 8, '毛孩子驿站', '近地铁，接送方便', '91330106MA1XXXXX05', '文三路188号', '浙江省', '杭州市', '西湖区',
        '13800000007', 'https://example.com/shop/5.jpg', 3, 45, 82.00, 4.72, 92, 1, NULL, 1, 30.274084, 120.155070,
        NOW(), NOW()),
-- 下面 15 行：为满足“每表≥15行”，补充更多商家账号（保证 user_id 唯一）
       (6, 19, '爪爪乐园分店A', '连锁分店（A）', '91320500MA1XXXXX06', '观前街18号', '江苏省', '苏州市', '姑苏区',
        '13800000020', 'https://example.com/shop/6.jpg', 3, 30, 79.00, 4.61, 33, 1, NULL, 1, 31.302000, 120.620100,
        NOW(), NOW()),
       (7, 20, '爱宠之家分店B', '连锁分店（B）', '91320500MA1XXXXX07', '月亮湾路8号', '江苏省', '苏州市', '工业园区',
        '13800000021', 'https://example.com/shop/7.jpg', 3, 28, 75.00, 4.55, 21, 1, NULL, 1, 31.305000, 120.730000,
        NOW(), NOW()),
       (8, 21, '宠物天堂VIP馆', 'VIP专属护理', '91310115MA1XXXXX08', '世纪大道1号', '上海市', '上海市', '浦东新区',
        '13800000022', 'https://example.com/shop/8.jpg', 3, 25, 158.00, 4.96, 58, 2, '拒绝：执照信息不完整', 0,
        31.233000, 121.500000, NOW(), NOW()),
       (9, 22, '温馨小窝2号店', '家庭式寄养（2号）', '91110105MA1XXXXX09', '酒仙桥路20号', '北京市', '北京市', '朝阳区',
        '13800000023', 'https://example.com/shop/9.jpg', 3, 22, 80.00, 4.50, 19, 0, '待审核：补充场地视频', 1, 39.985000,
        116.500000, NOW(), NOW()),
       (10, 23, '毛孩子宠物会所', '会所级服务', '91330106MA1XXXXX10', '灵隐路77号', '浙江省', '杭州市', '西湖区',
        '13800000024', 'https://example.com/shop/10.jpg', 3, 55, 120.00, 4.88, 146, 1, NULL, 1, 30.250000, 120.120000,
        NOW(), NOW()),
       (11, 24, '萌宠乐园旗舰店', '旗舰店，面积更大', '91320500MA1XXXXX11', '人民路1号', '江苏省', '苏州市', '姑苏区',
        '13800000025', 'https://example.com/shop/11.jpg', 3, 80, 99.00, 4.92, 310, 1, NULL, 1, 31.295000, 120.610000,
        NOW(), NOW()),
       (12, 25, '爱宠之家旗舰店', '旗舰店', '91320500MA1XXXXX12', '独墅湖大道66号', '江苏省', '苏州市', '工业园区',
        '13800000026', 'https://example.com/shop/12.jpg', 3, 70, 92.00, 4.80, 220, 1, NULL, 1, 31.280000, 120.720000,
        NOW(), NOW()),
       (13, 26, '宠物天堂分店C', '分店（C）', '91310115MA1XXXXX13', '张江路333号', '上海市', '上海市', '浦东新区',
        '13800000027', 'https://example.com/shop/13.jpg', 3, 38, 90.00, 4.65, 44, 1, NULL, 1, 31.210000, 121.600000,
        NOW(), NOW()),
       (14, 27, '温馨宠物屋', '主打猫咪寄养', '91110105MA1XXXXX14', '三里屯路88号', '北京市', '北京市', '朝阳区',
        '13800000028', 'https://example.com/shop/14.jpg', 1, 26, 85.00, 4.66, 51, 1, NULL, 1, 39.930000, 116.450000,
        NOW(), NOW()),
       (15, 28, '宠物欢乐谷', '大型活动空间', '91330106MA1XXXXX15', '西溪路99号', '浙江省', '杭州市', '西湖区',
        '13800000029', 'https://example.com/shop/15.jpg', 3, 65, 95.00, 4.76, 77, 1, NULL, 1, 30.290000, 120.090000,
        NOW(), NOW()),
       (16, 29, '萌宠天地', '社区门店', '91320500MA1XXXXX16', '平江路88号', '江苏省', '苏州市', '姑苏区', '13800000030',
        'https://example.com/shop/16.jpg', 3, 20, 70.00, 4.40, 13, 1, NULL, 1, 31.310000, 120.630000, NOW(), NOW()),
       (17, 30, '爱心宠物寄养', '低价高性价比', '91320500MA1XXXXX17', '青剑湖路12号', '江苏省', '苏州市', '工业园区',
        '13800000031', 'https://example.com/shop/17.jpg', 3, 32, 68.00, 4.35, 9, 2, '拒绝：场地不达标', 0, 31.330000,
        120.760000, NOW(), NOW()),
       (18, 31, '宠物乐园', '社区型门店', '91310115MA1XXXXX18', '金科路66号', '上海市', '上海市', '浦东新区',
        '13800000032', 'https://example.com/shop/18.jpg', 3, 27, 86.00, 4.58, 17, 1, NULL, 1, 31.200000, 121.560000,
        NOW(), NOW()),
       (19, 32, '宝贝宠物中心', '提供接送与美容', '91110105MA1XXXXX19', '朝阳北路100号', '北京市', '北京市', '朝阳区',
        '13800000033', 'https://example.com/shop/19.jpg', 3, 40, 88.00, 4.71, 36, 1, NULL, 1, 39.920000, 116.520000,
        NOW(), NOW()),
       (20, 33, '宠物小天地', '小而美', '91330106MA1XXXXX20', '学院路20号', '浙江省', '杭州市', '西湖区', '13800000034',
        'https://example.com/shop/20.jpg', 3, 18, 72.00, 4.30, 7, 0, '待审核：补充消防证明', 1, 30.270000, 120.180000,
        NOW(), NOW());

-- 3) employee：25 行，覆盖 position(1/2/3/4) 与 status(0/1)
INSERT INTO `employee`
(`id`, `merchant_id`, `name`, `phone`, `id_card`, `position`, `current_load`, `max_load`, `status`, `hire_date`,
 `create_time`, `update_time`)
VALUES (1, 1, '张店长', '13900000001', '320500199001011234', 1, 3, 15, 1, '2024-01-15 09:00:00', NOW(), NOW()),
       (2, 1, '李护理', '13900000002', '320500199202021234', 2, 5, 12, 1, '2024-03-20 09:00:00', NOW(), NOW()),
       (3, 1, '王护理', '13900000003', '320500199303031234', 2, 4, 12, 1, '2024-05-10 09:00:00', NOW(), NOW()),
       (4, 1, '赵清洁', '13900000004', '320500199404041234', 3, 2, 10, 1, '2024-06-01 09:00:00', NOW(), NOW()),
       (5, 1, '刘护理', '13900000005', '320500199505051234', 2, 6, 12, 1, '2024-06-15 09:00:00', NOW(), NOW()),
       (6, 2, '陈店长', '13900000006', '320500199101011234', 1, 2, 15, 1, '2024-02-01 09:00:00', NOW(), NOW()),
       (7, 2, '周护理', '13900000007', '320500199205051234', 2, 6, 12, 1, '2024-04-15 09:00:00', NOW(), NOW()),
       (8, 2, '吴护理', '13900000008', '320500199306061234', 2, 5, 12, 1, '2024-04-20 09:00:00', NOW(), NOW()),
       (9, 2, '郑清洁', '13900000009', '320500199407071234', 3, 3, 10, 1, '2024-05-01 09:00:00', NOW(), NOW()),
       (10, 2, '孙其他', '13900000010', '320500199508081234', 4, 1, 8, 1, '2024-05-08 09:00:00', NOW(), NOW()),
       (11, 3, '林店长', '13900000011', '310115199001011234', 1, 4, 15, 1, '2023-12-01 09:00:00', NOW(), NOW()),
       (12, 3, '黄护理', '13900000012', '310115199202021234', 2, 8, 12, 1, '2024-01-10 09:00:00', NOW(), NOW()),
       (13, 3, '何护理', '13900000013', '310115199303031234', 2, 7, 12, 1, '2024-02-18 09:00:00', NOW(), NOW()),
       (14, 3, '罗清洁', '13900000014', '310115199404041234', 3, 4, 10, 1, '2024-03-08 09:00:00', NOW(), NOW()),
       (15, 3, '梁护理', '13900000015', '310115199505051234', 2, 9, 12, 1, '2024-03-20 09:00:00', NOW(), NOW()),
       (16, 4, '谢店长', '13900000016', '110105199001011234', 1, 2, 15, 1, '2024-01-05 09:00:00', NOW(), NOW()),
       (17, 4, '韩护理', '13900000017', '110105199202021234', 2, 4, 12, 1, '2024-02-12 09:00:00', NOW(), NOW()),
       (18, 4, '唐护理', '13900000018', '110105199303031234', 2, 3, 12, 1, '2024-03-14 09:00:00', NOW(), NOW()),
       (19, 4, '冯清洁', '13900000019', '110105199404041234', 3, 2, 10, 1, '2024-04-01 09:00:00', NOW(), NOW()),
       (20, 4, '曹其他', '13900000020', '110105199505051234', 4, 1, 8, 0, '2023-11-01 09:00:00', NOW(), NOW()),
       (21, 5, '邓店长', '13900000021', '330106199001011234', 1, 3, 15, 1, '2024-02-20 09:00:00', NOW(), NOW()),
       (22, 5, '彭护理', '13900000022', '330106199202021234', 2, 6, 12, 1, '2024-03-10 09:00:00', NOW(), NOW()),
       (23, 5, '曾护理', '13900000023', '330106199303031234', 2, 5, 12, 1, '2024-04-02 09:00:00', NOW(), NOW()),
       (24, 5, '吕清洁', '13900000024', '330106199404041234', 3, 3, 10, 1, '2024-04-18 09:00:00', NOW(), NOW()),
       (25, 5, '苏护理', '13900000025', '330106199505051234', 2, 7, 12, 1, '2024-05-05 09:00:00', NOW(), NOW());

-- 4) pet：24 行，覆盖 type(1/2/3) 与 neutered(0/1) 与 status(0/1)
INSERT INTO `pet`
(`id`, `user_id`, `name`, `type`, `breed`, `age`, `gender`, `weight`, `description`, `neutered`, `vaccination`,
 `images`, `status`, `create_time`, `update_time`)
VALUES (1, 9, '小白', 1, '英短蓝猫', 2.5, 0, 4.50, '性格温顺，喜欢安静', 1, '已接种狂犬疫苗、猫三联疫苗',
        'https://example.com/pet/1.jpg', 1, NOW(), NOW()),
       (2, 9, '豆豆', 2, '柯基犬', 1.5, 1, 10.50, '活泼好动，喜欢户外', 1, '已接种狂犬疫苗、犬五联疫苗',
        'https://example.com/pet/2.jpg', 1, NOW(), NOW()),
       (3, 9, '咪咪', 1, '布偶猫', 3.0, 0, 5.20, '温柔粘人，需要每天梳毛', 1, '已接种狂犬疫苗、猫三联疫苗',
        'https://example.com/pet/3.jpg', 1, NOW(), NOW()),
       (4, 9, '旺财', 2, '金毛犬', 4.0, 1, 28.00, '性格友善，喜欢游泳', 1, '已接种狂犬疫苗、犬八联疫苗',
        'https://example.com/pet/4.jpg', 1, NOW(), NOW()),
       (5, 10, '小黑', 2, '拉布拉多', 2.0, 1, 25.00, '聪明听话，训练有素', 0, '已接种狂犬疫苗、犬五联疫苗',
        'https://example.com/pet/5.jpg', 1, NOW(), NOW()),
       (6, 10, '花花', 1, '美短猫', 1.0, 0, 3.80, '活泼好动，好奇心强', 0, '已接种猫三联疫苗',
        'https://example.com/pet/6.jpg', 1, NOW(), NOW()),
       (7, 10, '大黄', 2, '泰迪犬', 3.5, 1, 6.50, '粘人爱叫，需要陪伴', 1, '已接种犬五联疫苗',
        'https://example.com/pet/7.jpg', 1, NOW(), NOW()),
       (8, 10, '小雪', 1, '波斯猫', 2.0, 0, 4.20, '毛发长，需要梳理', 1, '已接种猫三联疫苗',
        'https://example.com/pet/8.jpg', 1, NOW(), NOW()),
       (9, 11, '球球', 1, '加菲猫', 1.5, 1, 5.80, '爱吃罐头，性格慢热', 0, '已接种猫三联疫苗',
        'https://example.com/pet/9.jpg', 1, NOW(), NOW()),
       (10, 11, '来福', 2, '哈士奇', 2.5, 1, 20.00, '精力旺盛，拆家风险', 0, '已接种犬八联疫苗',
        'https://example.com/pet/10.jpg', 1, NOW(), NOW()),
       (11, 11, '圆圆', 1, '暹罗猫', 3.0, 0, 4.00, '爱叫，粘人', 1, '已接种狂犬疫苗、猫三联疫苗',
        'https://example.com/pet/11.jpg', 1, NOW(), NOW()),
       (12, 11, '多多', 2, '比熊犬', 1.0, 0, 5.50, '亲人，不挑食', 1, '已接种犬五联疫苗',
        'https://example.com/pet/12.jpg', 1, NOW(), NOW()),
       (13, 12, '团团', 1, '缅因猫', 2.0, 1, 8.50, '体型大，温顺', 0, '已接种猫三联疫苗',
        'https://example.com/pet/13.jpg', 1, NOW(), NOW()),
       (14, 12, '贝贝', 2, '边境牧羊犬', 3.0, 1, 18.00, '聪明，需要运动', 1, '已接种犬八联疫苗',
        'https://example.com/pet/14.jpg', 1, NOW(), NOW()),
       (15, 12, '咪咪2号', 1, '英短蓝白', 1.5, 0, 4.80, '胆小，怕生', 0, '已接种猫三联疫苗',
        'https://example.com/pet/15.jpg', 1, NOW(), NOW()),
       (16, 13, '小黑2号', 2, '德国牧羊犬', 4.0, 1, 30.00, '警惕性强，听指令', 1, '已接种犬八联疫苗',
        'https://example.com/pet/16.jpg', 1, NOW(), NOW()),
       (17, 13, '小白2号', 1, '英国长毛猫', 2.5, 0, 5.00, '喜欢晒太阳', 1, '已接种猫三联疫苗',
        'https://example.com/pet/17.jpg', 1, NOW(), NOW()),
       (18, 13, '大黄2号', 2, '柴犬', 2.0, 1, 10.00, '倔强，需要耐心', 0, '已接种犬五联疫苗',
        'https://example.com/pet/18.jpg', 1, NOW(), NOW()),
       (19, 14, '豆豆2号', 1, '挪威森林猫', 3.0, 1, 6.50, '喜欢爬高', 0, '已接种猫三联疫苗',
        'https://example.com/pet/19.jpg', 1, NOW(), NOW()),
       (20, 14, '旺财2号', 2, '萨摩耶', 2.0, 1, 25.00, '爱笑，掉毛多', 1, '已接种犬八联疫苗',
        'https://example.com/pet/20.jpg', 1, NOW(), NOW()),
       (21, 14, '咪咪3号', 1, '苏格兰折耳猫', 1.0, 0, 3.50, '安静，喜欢抱抱', 0, '已接种猫三联疫苗',
        'https://example.com/pet/21.jpg', 1, NOW(), NOW()),
       (22, 15, '小花', 1, '狸花猫', 2.0, 0, 4.00, '适应力强', 1, '已接种猫三联疫苗', 'https://example.com/pet/22.jpg',
        1, NOW(), NOW()),
       (23, 16, '阿黄', 2, '中华田园犬', 3.0, 1, 15.00, '不挑食，亲人', 0, '已接种犬五联疫苗',
        'https://example.com/pet/23.jpg', 0, NOW(), NOW()),
       (24, 17, '兔兔', 3, '垂耳兔', 1.0, 0, 2.00, '胆小，需安静环境', 0, '已接种基础疫苗',
        'https://example.com/pet/24.jpg', 1, NOW(), NOW());

-- 5) cage：20 行，覆盖 cage_type(1-5) 与 status(0/1)
INSERT INTO `cage`
(`id`, `merchant_id`, `cage_name`, `cage_type`, `total_count`, `available_count`, `base_price`, `description`, `images`,
 `status`, `create_time`, `update_time`)
VALUES (1, 1, '标准猫笼A区', 1, 10, 7, 68.00, '独立空间，3层活动区', 'https://example.com/cage/1.jpg', 1, NOW(), NOW()),
       (2, 1, '豪华猫套房', 5, 5, 3, 128.00, '双层空间，带观景窗', 'https://example.com/cage/2.jpg', 1, NOW(), NOW()),
       (3, 1, '小型犬笼', 2, 8, 6, 78.00, '适合5kg以下小型犬', 'https://example.com/cage/3.jpg', 1, NOW(), NOW()),
       (4, 1, '中型犬笼', 3, 6, 4, 98.00, '适合5-15kg中型犬', 'https://example.com/cage/4.jpg', 1, NOW(), NOW()),
       (5, 1, '大型犬笼', 4, 4, 3, 118.00, '适合15kg以上大型犬', 'https://example.com/cage/5.jpg', 1, NOW(), NOW()),
       (6, 2, '温馨猫笼', 1, 12, 10, 58.00, '温馨舒适，基础配置齐全', 'https://example.com/cage/6.jpg', 1, NOW(), NOW()),
       (7, 2, '标准犬笼', 2, 10, 8, 68.00, '标准配置，适合小型犬', 'https://example.com/cage/7.jpg', 1, NOW(), NOW()),
       (8, 2, '豪华犬套房', 5, 3, 2, 168.00, '豪华空间，包含独立玩耍区', 'https://example.com/cage/8.jpg', 1, NOW(),
        NOW()),
       (9, 3, '猫舍-浦东A', 1, 8, 6, 72.00, '靠窗位，安静', 'https://example.com/cage/9.jpg', 1, NOW(), NOW()),
       (10, 3, '中型犬舍-浦东B', 3, 6, 5, 108.00, '带独立饮水系统', 'https://example.com/cage/10.jpg', 1, NOW(), NOW()),
       (11, 4, '猫舍-朝阳A', 1, 10, 9, 70.00, '家庭式布置', 'https://example.com/cage/11.jpg', 1, NOW(), NOW()),
       (12, 4, '小型犬舍-朝阳B', 2, 8, 7, 80.00, '带玩具', 'https://example.com/cage/12.jpg', 1, NOW(), NOW()),
       (13, 5, '猫舍-西湖A', 1, 9, 7, 66.00, '靠近活动区', 'https://example.com/cage/13.jpg', 1, NOW(), NOW()),
       (14, 5, '大型犬舍-西湖B', 4, 5, 4, 130.00, '空间大，适合萨摩/金毛', 'https://example.com/cage/14.jpg', 1, NOW(),
        NOW()),
       (15, 6, '标准猫笼-分店A', 1, 6, 6, 62.00, '新增猫笼', 'https://example.com/cage/15.jpg', 1, NOW(), NOW()),
       (16, 7, '标准犬笼-分店B', 2, 6, 5, 65.00, '新增犬笼', 'https://example.com/cage/16.jpg', 1, NOW(), NOW()),
       (17, 11, '旗舰豪华猫套房', 5, 6, 4, 150.00, '旗舰配置', 'https://example.com/cage/17.jpg', 1, NOW(), NOW()),
       (18, 12, '旗舰中型犬舍', 3, 8, 6, 110.00, '旗舰配置', 'https://example.com/cage/18.jpg', 1, NOW(), NOW()),
       (19, 19, '综合服务笼舍', 3, 5, 5, 95.00, '兼容多类型', 'https://example.com/cage/19.jpg', 0, NOW(), NOW()),
       (20, 20, '待审核门店猫舍', 1, 4, 4, 60.00, '待审核门店演示', 'https://example.com/cage/20.jpg', 1, NOW(), NOW());

-- 6) pricing_rule：15 行，覆盖 rule_type(1/2/3) 与 status(0/1)
INSERT INTO `pricing_rule`
(`id`, `rule_name`, `rule_type`, `start_date`, `end_date`, `coefficient`, `description`, `status`, `create_time`,
 `update_time`)
VALUES (1, '春节溢价', 1, '2027-02-10', '2027-02-17', 1.50, '春节期间寄养价格上调50%', 1, NOW(), NOW()),
       (2, '国庆溢价', 1, '2026-10-01', '2026-10-07', 1.30, '国庆期间寄养价格上调30%', 1, NOW(), NOW()),
       (3, '端午溢价', 1, '2026-06-12', '2026-06-15', 1.20, '端午期间价格上调20%', 1, NOW(), NOW()),
       (4, '五一溢价', 1, '2026-05-01', '2026-05-05', 1.25, '五一期间价格上调25%', 1, NOW(), NOW()),
       (5, '中秋溢价', 1, '2026-09-25', '2026-09-27', 1.15, '中秋小幅溢价', 0, NOW(), NOW()),
       (6, '长期寄养折扣（7天以上）', 2, NULL, NULL, 0.90, '寄养7天以上享9折优惠', 1, NOW(), NOW()),
       (7, '长期寄养折扣（15天以上）', 2, NULL, NULL, 0.85, '寄养15天以上享85折优惠', 1, NOW(), NOW()),
       (8, '长期寄养折扣（30天以上）', 2, NULL, NULL, 0.80, '寄养30天以上享8折优惠', 1, NOW(), NOW()),
       (9, '新店开业折扣', 2, '2026-04-01', '2026-05-31', 0.88, '新店开业期间88折', 1, NOW(), NOW()),
       (10, '银卡会员折扣', 3, NULL, NULL, 0.95, '银卡会员享95折', 1, NOW(), NOW()),
       (11, '金卡会员折扣', 3, NULL, NULL, 0.90, '金卡会员享9折', 1, NOW(), NOW()),
       (12, '钻石会员折扣', 3, NULL, NULL, 0.85, '钻石会员享85折', 1, NOW(), NOW()),
       (13, '企业团体折扣', 3, NULL, NULL, 0.92, '企业团体客户折扣', 0, NOW(), NOW()),
       (14, '老客回访优惠', 3, NULL, NULL, 0.93, '老客回访立减/折扣组合', 1, NOW(), NOW()),
       (15, '周末小幅溢价', 1, NULL, NULL, 1.05, '周末小幅溢价（演示）', 1, NOW(), NOW());

-- 7) service_item：20 行，覆盖 service_type（寄养/接送/美容）与 status(0/1)
INSERT INTO `service_item`
(`id`, `merchant_id`, `service_name`, `service_type`, `price`, `description`, `status`, `create_time`, `update_time`)
VALUES (1, 1, '猫咪标准寄养', '寄养', 68.00, '标准猫舍，每日喂食2次', 1, NOW(), NOW()),
       (2, 1, '猫咪豪华寄养', '寄养', 128.00, '豪华猫套房，每日喂食3次', 1, NOW(), NOW()),
       (3, 1, '小型犬寄养', '寄养', 78.00, '标准犬舍，每日遛狗3次', 1, NOW(), NOW()),
       (4, 1, '宠物接送服务', '接送', 50.00, '市区内上门接送', 1, NOW(), NOW()),
       (5, 1, '基础洗澡', '美容', 80.00, '基础清洁洗护', 1, NOW(), NOW()),
       (6, 2, '猫咪温馨寄养', '寄养', 58.00, '温馨猫舍，每日喂食2次', 1, NOW(), NOW()),
       (7, 2, '狗狗标准寄养', '寄养', 68.00, '标准犬舍，每日遛狗2次', 1, NOW(), NOW()),
       (8, 2, '上门接送（含夜间）', '接送', 88.00, '夜间接送加收', 1, NOW(), NOW()),
       (9, 2, '精致修剪', '美容', 120.00, '修剪造型，含指甲护理', 1, NOW(), NOW()),
       (10, 3, 'VIP寄养（猫）', '寄养', 158.00, 'VIP房间，专属护理', 1, NOW(), NOW()),
       (11, 3, 'VIP寄养（犬）', '寄养', 178.00, 'VIP房间，专属护理', 1, NOW(), NOW()),
       (12, 3, '深度美容', '美容', 199.00, '深度清洁与护理', 0, NOW(), NOW()),
       (13, 4, '家庭式猫寄养', '寄养', 70.00, '家庭式环境，更少笼养', 1, NOW(), NOW()),
       (14, 4, '家庭式犬寄养', '寄养', 85.00, '家庭式环境，更多陪伴', 1, NOW(), NOW()),
       (15, 4, '接送（北京三环内）', '接送', 60.00, '三环内接送', 1, NOW(), NOW()),
       (16, 5, '湖景猫舍寄养', '寄养', 66.00, '靠近西湖，安静舒适', 1, NOW(), NOW()),
       (17, 5, '大型犬寄养', '寄养', 130.00, '适合大型犬', 1, NOW(), NOW()),
       (18, 5, '上门接送（杭州主城区）', '接送', 55.00, '杭州主城区接送', 1, NOW(), NOW()),
       (19, 1, '遛玩陪伴30分钟', '美容', 39.90, '单次遛玩陪伴服务', 1, NOW(), NOW()),
       (20, 2, '喂药服务', '美容', 29.90, '按次喂药（需用户提供药品）', 1, NOW(), NOW());

-- 8) boarding_order：20 行，覆盖 status(0-4) + agreement/insurance(0/1)
INSERT INTO `boarding_order`
(`id`, `order_no`, `user_id`, `merchant_id`, `pet_id`, `cage_id`, `start_time`, `end_time`, `total_price`, `status`,
 `agreement_signed`, `insurance_purchased`, `insurance_policy_no`, `remark`, `create_time`, `update_time`)
VALUES (1000000000001, 'ORD202604210001', 9, 1, 1, 1, '2026-05-01 09:00:00', '2026-05-08 18:00:00', 476.00, 0, 0, 0,
        NULL, '胆小，需安静', NOW(), NOW()),
       (1000000000002, 'ORD202604210002', 10, 2, 5, 7, '2026-05-02 09:00:00', '2026-05-05 18:00:00', 204.00, 0, 0, 0,
        NULL, '拉布拉多食量大', NOW(), NOW()),
       (1000000000003, 'ORD202604210003', 11, 3, 9, 9, '2026-05-10 09:00:00', '2026-05-20 18:00:00', 880.00, 0, 0, 0,
        NULL, '加菲猫偏胖', NOW(), NOW()),
       (1000000000004, 'ORD202604210004', 12, 4, 13, 11, '2026-05-15 09:00:00', '2026-05-22 18:00:00', 336.00, 0, 0, 0,
        NULL, '缅因猫需要大空间', NOW(), NOW()),
       (1000000000005, 'ORD202604210005', 13, 5, 16, 14, '2026-05-20 09:00:00', '2026-05-27 18:00:00', 546.00, 0, 0, 0,
        NULL, '牧羊犬怕生', NOW(), NOW()),
       (1000000000010, 'ORD202604180011', 10, 1, 6, 2, '2026-04-18 10:00:00', '2026-04-25 18:00:00', 476.00, 2, 1, 1,
        'INS2026041800011', '猫咪需要梳毛', NOW(), NOW()),
       (1000000000011, 'ORD202604170012', 11, 2, 10, 6, '2026-04-17 10:00:00', '2026-04-24 18:00:00', 756.00, 2, 1, 0,
        NULL, '哈士奇需多运动', NOW(), NOW()),
       (1000000000012, 'ORD202604160013', 12, 3, 14, 10, '2026-04-16 10:00:00', '2026-04-30 18:00:00', 2072.00, 2, 1, 1,
        'INS2026041600013', '边牧需要训练', NOW(), NOW()),
       (1000000000013, 'ORD202604190014', 13, 4, 17, 12, '2026-04-19 10:00:00', '2026-04-26 18:00:00', 476.00, 2, 1, 0,
        NULL, '长毛猫需梳理', NOW(), NOW()),
       (1000000000014, 'ORD202604180015', 14, 5, 20, 13, '2026-04-18 10:00:00', '2026-04-28 18:00:00', 1180.00, 2, 1, 1,
        'INS2026041800015', '萨摩耶掉毛多', NOW(), NOW()),
       (1000000000020, 'ORD202604100001', 9, 1, 3, 1, '2026-04-10 10:00:00', '2026-04-15 18:00:00', 340.00, 3, 1, 1,
        'INS2026041000001', '布偶猫需梳毛', NOW(), NOW()),
       (1000000000021, 'ORD202604100002', 9, 1, 2, 3, '2026-04-10 10:00:00', '2026-04-13 18:00:00', 234.00, 3, 1, 0,
        NULL, '柯基需要多遛', NOW(), NOW()),
       (1000000000022, 'ORD202604180001', 10, 2, 7, 7, '2026-04-18 10:00:00', '2026-04-25 18:00:00', 476.00, 3, 1, 1,
        'INS2026041800001', '泰迪怕冷', NOW(), NOW()),
       (1000000000023, 'ORD202604190001', 10, 2, 8, 6, '2026-04-19 10:00:00', '2026-04-22 18:00:00', 174.00, 3, 1, 0,
        NULL, '波斯猫易打结', NOW(), NOW()),
       (1000000000024, 'ORD202604150001', 11, 3, 11, 9, '2026-04-15 10:00:00', '2026-04-18 18:00:00', 216.00, 3, 1, 0,
        NULL, '暹罗猫爱叫', NOW(), NOW()),
       (1000000000025, 'ORD202604120001', 12, 4, 15, 11, '2026-04-12 10:00:00', '2026-04-16 18:00:00', 280.00, 4, 0, 0,
        NULL, '临时取消', NOW(), NOW()),
       (1000000000026, 'ORD202604130001', 13, 5, 18, 14, '2026-04-13 10:00:00', '2026-04-14 18:00:00', 130.00, 4, 0, 0,
        NULL, '临时有事取消', NOW(), NOW()),
       (1000000000027, 'ORD202604140001', 14, 1, 19, 2, '2026-04-14 10:00:00', '2026-04-17 18:00:00', 384.00, 1, 1, 0,
        NULL, '森林猫喜欢爬高', NOW(), NOW()),
       (1000000000028, 'ORD202604220001', 15, 2, 22, 6, '2026-04-22 10:00:00', '2026-04-25 18:00:00', 240.00, 1, 1, 0,
        NULL, '狸花猫适应力强', NOW(), NOW()),
       (1000000000029, 'ORD202604230001', 16, 4, 23, 12, '2026-04-23 10:00:00', '2026-04-26 18:00:00', 255.00, 1, 1, 1,
        'INS2026042300001', '田园犬亲人', NOW(), NOW());

-- 9) extra_charge：15 行，覆盖 charge_type(1/2/3) 与 status(0/1/2)
INSERT INTO `extra_charge`
(`id`, `order_id`, `charge_type`, `amount`, `description`, `images`, `status`, `create_time`, `update_time`)
VALUES (1, 1000000000010, 2, 39.90, '额外遛玩陪伴30分钟', NULL, 1, NOW(), NOW()),
       (2, 1000000000010, 3, 25.00, '购买猫条零食', NULL, 1, NOW(), NOW()),
       (3, 1000000000012, 1, 220.00, '肠胃不适送医检查', 'https://example.com/extra/3.jpg', 0, NOW(), NOW()),
       (4, 1000000000014, 2, 80.00, '额外洗澡服务', NULL, 1, NOW(), NOW()),
       (5, 1000000000020, 2, 60.00, '加餐猫条与罐头', NULL, 1, NOW(), NOW()),
       (6, 1000000000022, 3, 45.00, '购买玩具球', NULL, 2, NOW(), NOW()),
       (7, 1000000000023, 2, 120.00, '专业梳毛与护理', NULL, 1, NOW(), NOW()),
       (8, 1000000000024, 3, 35.00, '购买除味喷雾', NULL, 1, NOW(), NOW()),
       (9, 1000000000027, 2, 29.90, '喂药服务（按次）', NULL, 1, NOW(), NOW()),
       (10, 1000000000028, 3, 18.00, '一次性尿垫补充', NULL, 1, NOW(), NOW()),
       (11, 1000000000029, 1, 180.00, '轻微皮肤过敏送医', 'https://example.com/extra/11.jpg', 1, NOW(), NOW()),
       (12, 1000000000011, 2, 50.00, '加长遛狗时间', NULL, 0, NOW(), NOW()),
       (13, 1000000000013, 3, 40.00, '购买梳子', NULL, 1, NOW(), NOW()),
       (14, 1000000000014, 3, 60.00, '购买防脱毛梳', NULL, 1, NOW(), NOW()),
       (15, 1000000000012, 2, 199.00, '深度美容护理', NULL, 2, NOW(), NOW());

-- 10) feeding_record：至少 20 行（这里给 24 行），覆盖 meal_type(1/2/3) 与 appetite(1/2/3)
INSERT INTO `feeding_record`
(`id`, `order_id`, `meal_type`, `feed_time`, `food_amount`, `appetite`, `images`, `remark`, `create_time`)
VALUES (1, 1000000000010, 1, '2026-04-19 08:00:00', '50g猫粮', 1, 'https://example.com/feeding/1.jpg', '食欲良好',
        NOW()),
       (2, 1000000000010, 2, '2026-04-19 12:00:00', '50g猫粮', 1, NULL, NULL, NOW()),
       (3, 1000000000010, 3, '2026-04-19 18:00:00', '60g猫粮', 2, NULL, '加餐', NOW()),
       (4, 1000000000010, 1, '2026-04-20 08:00:00', '50g猫粮', 2, NULL, '食欲一般', NOW()),
       (5, 1000000000011, 1, '2026-04-18 08:00:00', '200g狗粮', 1, NULL, '精神好', NOW()),
       (6, 1000000000011, 2, '2026-04-18 12:00:00', '200g狗粮', 2, NULL, NULL, NOW()),
       (7, 1000000000011, 3, '2026-04-18 18:00:00', '250g狗粮', 1, NULL, '运动后加餐', NOW()),
       (8, 1000000000012, 1, '2026-04-17 08:00:00', '180g狗粮', 1, NULL, NULL, NOW()),
       (9, 1000000000012, 2, '2026-04-17 12:00:00', '180g狗粮', 2, NULL, NULL, NOW()),
       (10, 1000000000012, 3, '2026-04-17 18:00:00', '200g狗粮', 2, NULL, '吃得慢', NOW()),
       (11, 1000000000013, 1, '2026-04-20 08:00:00', '55g猫粮', 1, NULL, NULL, NOW()),
       (12, 1000000000013, 2, '2026-04-20 12:00:00', '55g猫粮', 1, NULL, NULL, NOW()),
       (13, 1000000000013, 3, '2026-04-20 18:00:00', '60g猫粮', 1, NULL, '状态稳定', NOW()),
       (14, 1000000000014, 1, '2026-04-19 08:00:00', '260g狗粮', 1, NULL, NULL, NOW()),
       (15, 1000000000014, 2, '2026-04-19 12:00:00', '260g狗粮', 1, NULL, NULL, NOW()),
       (16, 1000000000014, 3, '2026-04-19 18:00:00', '280g狗粮', 1, NULL, '很能吃', NOW()),
       (17, 1000000000027, 1, '2026-04-15 08:00:00', '60g猫粮', 3, NULL, '食欲较差', NOW()),
       (18, 1000000000027, 2, '2026-04-15 12:00:00', '60g猫粮', 2, NULL, '慢慢适应', NOW()),
       (19, 1000000000027, 3, '2026-04-15 18:00:00', '60g猫粮', 2, NULL, NULL, NOW()),
       (20, 1000000000028, 1, '2026-04-23 08:00:00', '50g猫粮', 1, NULL, NULL, NOW()),
       (21, 1000000000028, 2, '2026-04-23 12:00:00', '50g猫粮', 1, NULL, NULL, NOW()),
       (22, 1000000000028, 3, '2026-04-23 18:00:00', '55g猫粮', 1, NULL, NULL, NOW()),
       (23, 1000000000029, 1, '2026-04-24 08:00:00', '160g狗粮', 1, NULL, NULL, NOW()),
       (24, 1000000000029, 2, '2026-04-24 12:00:00', '160g狗粮', 2, NULL, '需要引导进食', NOW());

-- 11) health_check_log：至少 20 行（这里给 24 行），覆盖 is_abnormal(0/1)
INSERT INTO `health_check_log`
(`id`, `order_id`, `check_time`, `temperature`, `spirit`, `stool`, `is_abnormal`, `abnormal_description`, `images`,
 `handler`, `create_time`)
VALUES (1, 1000000000010, '2026-04-19 09:00:00', 38.5, 2, 1, 0, NULL, NULL, '李护理', NOW()),
       (2, 1000000000010, '2026-04-20 09:00:00', 38.6, 2, 1, 0, NULL, NULL, '王护理', NOW()),
       (3, 1000000000011, '2026-04-18 09:00:00', 39.1, 1, 2, 1, '体温偏高，轻微软便', NULL, '周护理', NOW()),
       (4, 1000000000011, '2026-04-19 09:00:00', 38.8, 1, 1, 0, NULL, NULL, '周护理', NOW()),
       (5, 1000000000012, '2026-04-17 09:00:00', 38.9, 2, 1, 0, NULL, NULL, '黄护理', NOW()),
       (6, 1000000000012, '2026-04-18 09:00:00', 39.3, 3, 3, 1, '精神萎靡，粪便异常', NULL, '黄护理', NOW()),
       (7, 1000000000012, '2026-04-19 09:00:00', 38.7, 2, 1, 0, NULL, NULL, '何护理', NOW()),
       (8, 1000000000013, '2026-04-20 09:00:00', 38.4, 2, 1, 0, NULL, NULL, '韩护理', NOW()),
       (9, 1000000000013, '2026-04-21 09:00:00', 38.5, 2, 1, 0, NULL, NULL, '唐护理', NOW()),
       (10, 1000000000014, '2026-04-19 09:00:00', 38.6, 1, 1, 0, NULL, NULL, '彭护理', NOW()),
       (11, 1000000000014, '2026-04-20 09:00:00', 38.7, 1, 1, 0, NULL, NULL, '曾护理', NOW()),
       (12, 1000000000020, '2026-04-11 09:00:00', 38.6, 2, 1, 0, NULL, 'https://example.com/health/12.jpg', '李护理',
        NOW()),
       (13, 1000000000020, '2026-04-12 09:00:00', 38.7, 2, 1, 0, NULL, NULL, '李护理', NOW()),
       (14, 1000000000022, '2026-04-19 09:00:00', 38.8, 2, 1, 0, NULL, NULL, '吴护理', NOW()),
       (15, 1000000000023, '2026-04-20 09:00:00', 38.7, 2, 2, 1, '轻微软便，观察', NULL, '吴护理', NOW()),
       (16, 1000000000023, '2026-04-21 09:00:00', 38.6, 2, 1, 0, NULL, NULL, '郑清洁', NOW()),
       (17, 1000000000027, '2026-04-15 09:00:00', 38.9, 2, 1, 0, NULL, NULL, '王护理', NOW()),
       (18, 1000000000028, '2026-04-23 09:00:00', 38.4, 2, 1, 0, NULL, NULL, '周护理', NOW()),
       (19, 1000000000029, '2026-04-24 09:00:00', 39.0, 2, 1, 0, NULL, NULL, '韩护理', NOW()),
       (20, 1000000000029, '2026-04-25 09:00:00', 39.4, 3, 2, 1, '皮肤过敏抓挠，已用药', NULL, '韩护理', NOW()),
       (21, 1000000000010, '2026-04-21 09:00:00', 38.5, 2, 1, 0, NULL, NULL, '李护理', NOW()),
       (22, 1000000000011, '2026-04-20 09:00:00', 38.7, 1, 1, 0, NULL, NULL, '周护理', NOW()),
       (23, 1000000000012, '2026-04-20 09:00:00', 38.6, 2, 1, 0, NULL, NULL, '何护理', NOW()),
       (24, 1000000000013, '2026-04-22 09:00:00', 38.4, 2, 1, 0, NULL, NULL, '唐护理', NOW());

-- 12) bathing_record：至少 15 行（这里给 16 行），覆盖 service_type 多值
INSERT INTO `bathing_record`
(`id`, `order_id`, `service_type`, `service_time`, `duration`, `description`, `images`, `handler`, `create_time`)
VALUES (1, 1000000000010, '洗澡', '2026-04-20 14:00:00', 45, '全身洗浴，修剪指甲', NULL, '赵清洁', NOW()),
       (2, 1000000000010, '遛玩', '2026-04-21 15:00:00', 30, '陪伴玩耍', NULL, '李护理', NOW()),
       (3, 1000000000011, '遛玩', '2026-04-18 15:00:00', 40, '户外遛狗，接飞盘', NULL, '吴护理', NOW()),
       (4, 1000000000011, '美容', '2026-04-19 14:00:00', 60, '基础梳毛', NULL, '郑清洁', NOW()),
       (5, 1000000000012, '洗澡', '2026-04-18 14:00:00', 60, '全身洗浴', NULL, '罗清洁', NOW()),
       (6, 1000000000012, '其他', '2026-04-19 16:00:00', 20, '喂药服务', NULL, '何护理', NOW()),
       (7, 1000000000013, '美容', '2026-04-21 14:00:00', 70, '长毛猫梳理', NULL, '冯清洁', NOW()),
       (8, 1000000000014, '遛玩', '2026-04-19 16:00:00', 45, '河边散步', NULL, '曾护理', NOW()),
       (9, 1000000000020, '洗澡', '2026-04-12 14:00:00', 50, '基础洗护', NULL, '赵清洁', NOW()),
       (10, 1000000000022, '美容', '2026-04-20 14:00:00', 70, '泰迪修剪造型', NULL, '郑清洁', NOW()),
       (11, 1000000000023, '美容', '2026-04-21 14:00:00', 60, '波斯猫除结梳毛', NULL, '吴护理', NOW()),
       (12, 1000000000024, '遛玩', '2026-04-16 15:30:00', 30, '室内玩耍', NULL, '黄护理', NOW()),
       (13, 1000000000027, '其他', '2026-04-15 11:00:00', 15, '适应训练与安抚', NULL, '王护理', NOW()),
       (14, 1000000000028, '洗澡', '2026-04-24 14:00:00', 45, '简单洗护', NULL, '周护理', NOW()),
       (15, 1000000000029, '其他', '2026-04-25 10:30:00', 10, '外用药涂抹', NULL, '韩护理', NOW()),
       (16, 1000000000029, '遛玩', '2026-04-25 16:00:00', 35, '户外散步', NULL, '唐护理', NOW());

-- 13) board：20 行，覆盖 board_type(0/1) + audit_status(0/1/2) + status(0/1/2) + top(0/1)
INSERT INTO `board`
(`id`, `merchant_id`, `user_id`, `title`, `content`, `pet_type`, `board_type`, `start_date`, `end_date`,
 `expected_price`,
 `actual_price`, `address`, `province`, `city`, `district`, `special_requirements`, `images`, `status`, `views`,
 `contacts`,
 `top`, `audit_status`, `audit_remark`, `create_time`, `update_time`)
VALUES (1, NULL, 9, '找猫咪寄养，国庆5天', '国庆出游，需要找人照顾英短', 1, 0, '2026-10-01 09:00:00',
        '2026-10-06 18:00:00', 100.00, NULL, '阳光路', '江苏省', '苏州市', '姑苏区', '需要每日梳毛', NULL, 1, 256, 12,
        0, 1, NULL, NOW(), NOW()),
       (2, NULL, 10, '找狗狗寄养，春节7天', '春节回老家，需要寄养拉布拉多', 2, 0, '2027-02-10 09:00:00',
        '2027-02-17 18:00:00', 150.00, NULL, '文三路', '浙江省', '杭州市', '西湖区', NULL, NULL, 1, 189, 8, 0, 1, NULL,
        NOW(), NOW()),
       (3, 1, NULL, '春节接寄养订单（苏州）', '春节期间正常营业，提前预订享优惠', 3, 1, '2027-02-10 09:00:00',
        '2027-02-17 18:00:00', NULL, 128.00, '人民路', '江苏省', '苏州市', '姑苏区', NULL, NULL, 1, 567, 35, 1, 1, NULL,
        NOW(), NOW()),
       (4, 2, NULL, '五一寄养可预订（园区）', '五一仍有空位，欢迎预订', 1, 1, '2026-05-01 09:00:00', '2026-05-05 18:00:00',
        NULL, 68.00, '独墅湖大道', '江苏省', '苏州市', '工业园区', NULL, NULL, 1, 234, 18, 0, 1, NULL, NOW(), NOW()),
       (5, NULL, 11, '找哈士奇寄养，周末2天', '周末出差，需要临时寄养', 2, 0, '2026-04-26 09:00:00',
        '2026-04-28 18:00:00', 130.00, NULL, '花木路', '上海市', '上海市', '浦东新区', NULL, NULL, 1, 98, 5, 0, 1, NULL,
        NOW(), NOW()),
       (6, NULL, 12, '找猫咪端午寄养3天', '端午出游，需要照顾猫咪', 1, 0, '2026-06-12 09:00:00', '2026-06-15 18:00:00',
        80.00, NULL, '望京路', '北京市', '北京市', '朝阳区', NULL, NULL, 1, 145, 7, 0, 0, '待审核：补充宠物疫苗证明',
        NOW(), NOW()),
       (7, 3, NULL, 'VIP猫寄养预约', 'VIP房间少量名额', 1, 1, '2026-05-10 09:00:00', '2026-05-20 18:00:00', NULL,
        158.00, '世纪大道', '上海市', '上海市', '浦东新区', NULL, NULL, 1, 302, 20, 1, 2, '拒绝：门店审核未通过', NOW(),
        NOW()),
       (8, 4, NULL, '家庭式寄养招募', '更少笼养，更多陪伴', 2, 1, '2026-05-15 09:00:00', '2026-05-22 18:00:00', NULL,
        85.00, '三里屯', '北京市', '北京市', '朝阳区', NULL, NULL, 1, 88, 6, 0, 1, NULL, NOW(), NOW()),
       (9, 5, NULL, '湖景猫舍可预订', '环境安静，适合胆小猫', 1, 1, '2026-05-20 09:00:00', '2026-05-27 18:00:00', NULL,
        66.00, '西溪路', '浙江省', '杭州市', '西湖区', NULL, NULL, 1, 120, 9, 0, 1, NULL, NOW(), NOW()),
       (10, NULL, 13, '找柴犬寄养1天', '临时外出一天', 2, 0, '2026-04-30 09:00:00', '2026-05-01 18:00:00', 90.00, NULL,
        '平江路', '江苏省', '苏州市', '姑苏区', NULL, NULL, 0, 12, 1, 0, 1, NULL, NOW(), NOW()),
       (11, NULL, 14, '找萨摩耶寄养10天', '需要大型犬寄养', 2, 0, '2026-05-05 09:00:00', '2026-05-15 18:00:00', 160.00,
        NULL, '灵隐路', '浙江省', '杭州市', '西湖区', '每天遛玩2次', NULL, 1, 66, 4, 0, 1, NULL, NOW(), NOW()),
       (12, 11, NULL, '旗舰店豪华猫套房', '限量豪华房', 1, 1, '2026-06-01 09:00:00', '2026-06-15 18:00:00', NULL,
        150.00, '人民路1号', '江苏省', '苏州市', '姑苏区', NULL, NULL, 1, 400, 40, 1, 1, NULL, NOW(), NOW()),
       (13, 12, NULL, '旗舰犬舍预订', '中型犬舍预订', 2, 1, '2026-06-01 09:00:00', '2026-06-10 18:00:00', NULL, 110.00,
        '独墅湖大道66号', '江苏省', '苏州市', '工业园区', NULL, NULL, 2, 220, 18, 0, 1, NULL, NOW(), NOW()),
       (14, NULL, 15, '找狸花猫寄养2天', '短期寄养', 1, 0, '2026-05-02 09:00:00', '2026-05-04 18:00:00', 70.00, NULL,
        '月亮湾路', '江苏省', '苏州市', '工业园区', NULL, NULL, 1, 15, 2, 0, 1, NULL, NOW(), NOW()),
       (15, NULL, 16, '找田园犬寄养3天', '需要接送', 2, 0, '2026-05-03 09:00:00', '2026-05-06 18:00:00', 100.00, NULL,
        '朝阳北路', '北京市', '北京市', '朝阳区', '最好提供接送', NULL, 1, 33, 3, 0, 1, NULL, NOW(), NOW()),
       (16, 19, NULL, '宠物中心接送+美容优惠', '接送+美容组合优惠', 3, 1, '2026-05-01 09:00:00', '2026-05-31 18:00:00',
        NULL, 99.00, '朝阳北路100号', '北京市', '北京市', '朝阳区', NULL, NULL, 1, 77, 6, 0, 1, NULL, NOW(), NOW()),
       (17, 20, NULL, '待审核门店开业活动', '开业寄养优惠', 1, 1, '2026-04-25 09:00:00', '2026-05-10 18:00:00', NULL,
        60.00, '学院路20号', '浙江省', '杭州市', '西湖区', NULL, NULL, 1, 9, 1, 0, 0, '待审核：门店信息待完善', NOW(),
        NOW()),
       (18, NULL, 17, '找兔子寄养2天', '垂耳兔，需要安静环境', 3, 0, '2026-05-08 09:00:00', '2026-05-10 18:00:00', 80.00,
        NULL, '金科路', '上海市', '上海市', '浦东新区', '不与犬类同区', NULL, 1, 18, 2, 0, 1, NULL, NOW(), NOW()),
       (19, 2, NULL, '园区猫寄养周末加价说明', '周末小幅溢价', 1, 1, '2026-04-25 09:00:00', '2026-04-28 18:00:00', NULL,
        72.00, '月亮湾路8号', '江苏省', '苏州市', '工业园区', NULL, NULL, 1, 54, 4, 0, 1, NULL, NOW(), NOW()),
       (20, NULL, 10, '找波斯猫寄养4天', '毛发需要护理', 1, 0, '2026-05-12 09:00:00', '2026-05-16 18:00:00', 120.00,
        NULL, '观前街', '江苏省', '苏州市', '姑苏区', '每日梳毛+拍照反馈', NULL, 1, 22, 3, 0, 2, '拒绝：需求描述不清晰',
        NOW(), NOW());

-- 14) review：20 行，覆盖评分 1-5 + 匿名/回复
INSERT INTO `review`
(`id`, `order_id`, `user_id`, `merchant_id`, `overall_rating`, `service_attitude`, `environment_hygiene`, `pet_status`,
 `is_anonymous`, `content`, `images`, `reply`, `create_time`, `reply_time`)
VALUES (2000000000001, 1000000000020, 9, 1, 5, 5, 5, 5, 0, '非常好的寄养体验！工作人员很专业', NULL, '感谢支持，欢迎再来',
        NOW(), NOW()),
       (2000000000002, 1000000000021, 9, 1, 4, 4, 5, 4, 0, '服务不错，猫咪状态很好', NULL, NULL, NOW(), NULL),
       (2000000000003, 1000000000022, 10, 2, 5, 5, 5, 5, 0, '泰迪护理到位，很满意', NULL, '谢谢好评', NOW(), NOW()),
       (2000000000004, 1000000000023, 10, 2, 3, 4, 3, 3, 1, '匿名：波斯猫有点紧张', NULL, '我们已加强安抚', NOW(),
        NOW()),
       (2000000000005, 1000000000024, 11, 3, 4, 4, 4, 4, 0, '暹罗猫比较吵但处理得不错', NULL, NULL, NOW(), NULL),
       (2000000000006, 1000000000010, 10, 1, 5, 5, 5, 5, 0, '寄养中反馈及时，照片很多',
        'https://example.com/review/6.jpg', '感谢信任', NOW(), NOW()),
       (2000000000007, 1000000000011, 11, 2, 4, 4, 4, 4, 0, '哈士奇遛得很开心', NULL, NULL, NOW(), NULL),
       (2000000000008, 1000000000012, 12, 3, 2, 2, 3, 2, 0, '有一天体温偏高，沟通略慢', NULL, '已优化值班机制', NOW(),
        NOW()),
       (2000000000009, 1000000000013, 13, 4, 5, 5, 4, 5, 0, '长毛猫梳理很细致', NULL, '谢谢支持', NOW(), NOW()),
       (2000000000010, 1000000000014, 14, 5, 5, 5, 5, 5, 0, '萨摩耶照顾得很好', NULL, NULL, NOW(), NULL),
       (2000000000011, 1000000000027, 14, 1, 3, 3, 4, 3, 0, '森林猫前两天不太吃', NULL, '已增加安抚与引导', NOW(),
        NOW()),
       (2000000000012, 1000000000028, 15, 2, 5, 5, 5, 5, 0, '狸花猫适应很快', NULL, NULL, NOW(), NULL),
       (2000000000013, 1000000000029, 16, 4, 4, 4, 4, 4, 0, '田园犬很亲人，接送方便', NULL, '感谢选择', NOW(), NOW()),
       (2000000000014, 1000000000020, 9, 1, 5, 5, 5, 4, 1, '匿名：整体不错', NULL, NULL, NOW(), NULL),
       (2000000000015, 1000000000022, 10, 2, 4, 4, 4, 4, 0, '会主动沟通情况', NULL, NULL, NOW(), NULL),
       (2000000000016, 1000000000023, 10, 2, 3, 3, 3, 3, 0, '梳毛还可以更细', NULL, '已安排复训', NOW(), NOW()),
       (2000000000017, 1000000000024, 11, 3, 4, 4, 4, 4, 0, '环境干净', NULL, NULL, NOW(), NULL),
       (2000000000018, 1000000000010, 10, 1, 5, 5, 5, 5, 0, '照片反馈很及时', NULL, NULL, NOW(), NULL),
       (2000000000019, 1000000000011, 11, 2, 4, 5, 4, 4, 0, '遛狗频次足够', NULL, NULL, NOW(), NULL),
       (2000000000020, 1000000000013, 13, 4, 5, 5, 5, 5, 0, '很贴心，会提醒注意事项', NULL, '谢谢认可', NOW(), NOW());

-- 15) chat_message：至少 20 行（这里给 24 行），覆盖 message_type(0/1/2) 与已读/未读
INSERT INTO `chat_message`
(`id`, `sender_id`, `receiver_id`, `order_id`, `message_type`, `content`, `is_read`, `send_time`, `read_time`,
 `create_time`)
VALUES (1, 9, 4, 1000000000020, 0, '你好，我的布偶猫需要每天梳毛', 1, NOW(), NOW(), NOW()),
       (2, 4, 9, 1000000000020, 0, '没问题，我们会安排护理师', 1, NOW(), NOW(), NOW()),
       (3, 10, 5, 1000000000022, 0, '泰迪比较怕生', 1, NOW(), NOW(), NOW()),
       (4, 5, 10, 1000000000022, 0, '已备注，会先适应环境', 1, NOW(), NOW(), NOW()),
       (5, 11, 6, 1000000000024, 0, '暹罗猫爱叫，麻烦多安抚', 1, NOW(), NOW(), NOW()),
       (6, 6, 11, 1000000000024, 0, '好的，我们会多陪伴', 1, NOW(), NOW(), NOW()),
       (7, 14, 8, 1000000000014, 1, 'https://example.com/chat/img1.jpg', 1, NOW(), NOW(), NOW()),
       (8, 8, 14, 1000000000014, 0, '已收到，入住当天会再拍视频', 1, NOW(), NOW(), NOW()),
       (9, 10, 4, 1000000000010, 0, '可以多拍些照片吗', 1, NOW(), NOW(), NOW()),
       (10, 4, 10, 1000000000010, 0, '可以，每天至少2次反馈', 1, NOW(), NOW(), NOW()),
       (11, 12, 6, 1000000000012, 0, '边牧需要训练一下基础指令', 1, NOW(), NOW(), NOW()),
       (12, 6, 12, 1000000000012, 2, 'https://example.com/chat/voice1.amr', 0, NOW(), NULL, NOW()),
       (13, 13, 7, 1000000000025, 0, '我想取消订单', 1, NOW(), NOW(), NOW()),
       (14, 7, 13, 1000000000025, 0, '已帮你取消，欢迎下次', 1, NOW(), NOW(), NOW()),
       (15, 15, 5, 1000000000028, 0, '狸花猫不挑食', 1, NOW(), NOW(), NOW()),
       (16, 5, 15, 1000000000028, 0, '收到，会按时喂食', 1, NOW(), NOW(), NOW()),
       (17, 16, 7, 1000000000029, 0, '需要接送服务', 1, NOW(), NOW(), NOW()),
       (18, 7, 16, 1000000000029, 0, '可以，已安排接送时间', 1, NOW(), NOW(), NOW()),
       (19, 9, 4, 1000000000001, 0, '我想了解国庆档期', 0, NOW(), NULL, NOW()),
       (20, 4, 9, 1000000000001, 0, '国庆有空位，请尽快下单', 0, NOW(), NULL, NOW()),
       (21, 10, 5, 1000000000002, 0, '我这边可能要延长一天', 0, NOW(), NULL, NOW()),
       (22, 5, 10, 1000000000002, 0, '可以延长，系统里改时间即可', 0, NOW(), NULL, NOW()),
       (23, 13, 8, NULL, 0, '请问你们支持上门接送吗', 1, NOW(), NOW(), NOW()),
       (24, 8, 13, NULL, 0, '支持，范围内可预约', 1, NOW(), NOW(), NOW());

-- 16) emergency_work_order：15 行，覆盖 work_order_type(1-4) + status(0-3) + handler_id 有/无
INSERT INTO `emergency_work_order`
(`id`, `order_id`, `merchant_id`, `user_id`, `work_order_type`, `title`, `description`, `images`, `status`,
 `handler_id`, `handle_result`, `create_time`, `update_time`, `handle_time`)
VALUES (1, 1000000000012, 3, 12, 1, '宠物体温异常', '体温39.3℃，精神萎靡，已送医检查', NULL, 2, 1,
        '已就医并恢复，建议调整饮食', NOW(), NOW(), NOW()),
       (2, 1000000000023, 2, 10, 2, '服务质量投诉', '梳毛不够细致，猫咪打结', NULL, 1, 2, '已安排专人复查并培训', NOW(),
        NOW(), NOW()),
       (3, 1000000000025, 4, 13, 3, '退款申请', '订单已取消，申请全额退款', NULL, 2, 1, '同意退款', NOW(), NOW(), NOW()),
       (4, 1000000000010, 1, 10, 4, '其他问题', '询问是否可以增加遛玩服务', NULL, 3, 1, '已添加增值服务选项', NOW(),
        NOW(), NOW()),
       (5, 1000000000029, 4, 16, 1, '皮肤过敏', '宠物抓挠明显，申请送医', NULL, 1, 3, '已安排送医并记录用药', NOW(),
        NOW(), NOW()),
       (6, NULL, 1, 9, 2, '咨询投诉', '疑似价格不透明', NULL, 0, NULL, NULL, NOW(), NOW(), NULL),
       (7, 1000000000020, 1, 9, 4, '加拍视频请求', '希望每天多发一次视频', NULL, 3, 2, '已安排每日视频', NOW(), NOW(),
        NOW()),
       (8, 1000000000011, 2, 11, 1, '轻微发热', '体温39.1℃，观察中', NULL, 1, 1, '已复测正常', NOW(), NOW(), NOW()),
       (9, 1000000000022, 2, 10, 4, '其他', '询问接送时间调整', NULL, 2, 2, '已调整为晚间接送', NOW(), NOW(), NOW()),
       (10, 1000000000024, 3, 11, 2, '噪音问题', '暹罗猫夜间叫声影响休息', NULL, 3, 1, '已调整到更安静房间', NOW(),
        NOW(), NOW()),
       (11, NULL, 5, 14, 3, '退款申请', '待接单订单取消', NULL, 2, 3, '已按规则退款', NOW(), NOW(), NOW()),
       (12, 1000000000027, 1, 14, 1, '食欲较差', '前两餐不进食', NULL, 1, 2, '已安抚并更换口粮', NOW(), NOW(), NOW()),
       (13, 1000000000028, 2, 15, 4, '其他', '申请提前接回', NULL, 0, NULL, NULL, NOW(), NOW(), NULL),
       (14, 1000000000013, 4, 13, 2, '服务投诉', '沟通回复不及时', NULL, 2, 3, '已优化值班响应', NOW(), NOW(), NOW()),
       (15, 1000000000014, 5, 14, 1, '轻微软便', '观察粪便状态', NULL, 3, 2, '已恢复正常', NOW(), NOW(), NOW());

-- 完成提示
SELECT '=== PetBoard 审核清单版数据库初始化完成！===' AS message;
SELECT '统一密码（明文登录）：admin123' AS tip;
