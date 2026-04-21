-- ========================================
-- PetBoard 数据库初始化脚本 V5.0 - 精简版
-- 数据库：pet_board
-- 创建日期：2026-04-21
-- 说明：表结构与实体类100%匹配，包含基础测试数据
-- ========================================

CREATE
DATABASE IF NOT EXISTS `pet_board` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE
`pet_board`;

-- ========================================
-- 1. 用户表 user
-- ========================================
DROP TABLE IF EXISTS `user`;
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
-- 2. 宠物表 pet
-- ========================================
DROP TABLE IF EXISTS `pet`;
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
    KEY           `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='宠物表';

-- ========================================
-- 3. 商家表 merchant
-- ========================================
DROP TABLE IF EXISTS `merchant`;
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
    KEY               `idx_location` (`longitude`, `latitude`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商家表';

-- ========================================
-- 4. 员工表 employee
-- ========================================
DROP TABLE IF EXISTS `employee`;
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
    KEY            `idx_merchant_id` (`merchant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='员工表';

-- ========================================
-- 5. 笼舍配置表 cage
-- ========================================
DROP TABLE IF EXISTS `cage`;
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
    KEY               `idx_merchant_id` (`merchant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='笼舍配置表';

-- ========================================
-- 6. 定价规则表 pricing_rule
-- ========================================
DROP TABLE IF EXISTS `pricing_rule`;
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
    KEY           `idx_rule_type` (`rule_type`),
    KEY           `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='定价规则表';

-- ========================================
-- 7. 服务项目表 service_item
-- ========================================
DROP TABLE IF EXISTS `service_item`;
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
    KEY            `idx_merchant_id` (`merchant_id`),
    KEY            `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='服务项目表';

-- ========================================
-- 8. 寄养订单表 boarding_order
-- ========================================
DROP TABLE IF EXISTS `boarding_order`;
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
    UNIQUE KEY `uk_order_no` (`order_no`),
    KEY                   `idx_user_id` (`user_id`),
    KEY                   `idx_merchant_id` (`merchant_id`),
    KEY                   `idx_status` (`status`),
    KEY                   `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='寄养订单表';

-- ========================================
-- 9. 额外费用表 extra_charge
-- ========================================
DROP TABLE IF EXISTS `extra_charge`;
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
    KEY           `idx_order_id` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='额外费用表';

-- ========================================
-- 10. 喂养记录表 feeding_record
-- ========================================
DROP TABLE IF EXISTS `feeding_record`;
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
    KEY           `idx_order_id` (`order_id`),
    KEY           `idx_feed_time` (`feed_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='喂养记录表';

-- ========================================
-- 11. 健康检测表 health_check_log
-- ========================================
DROP TABLE IF EXISTS `health_check_log`;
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
    KEY                    `idx_order_id` (`order_id`),
    KEY                    `idx_is_abnormal` (`is_abnormal`),
    KEY                    `idx_check_time` (`check_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='健康检测表';

-- ========================================
-- 12. 增值服务记录表 bathing_record
-- ========================================
DROP TABLE IF EXISTS `bathing_record`;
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
    KEY            `idx_order_id` (`order_id`),
    KEY            `idx_service_time` (`service_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='增值服务记录表';

-- ========================================
-- 13. 寄养看板/帖子表 board
-- ========================================
DROP TABLE IF EXISTS `board`;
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
    KEY                    `idx_merchant_id` (`merchant_id`),
    KEY                    `idx_user_id` (`user_id`),
    KEY                    `idx_board_type` (`board_type`),
    KEY                    `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='寄养服务看板/帖子表';

-- ========================================
-- 14. 评价表 review
-- ========================================
DROP TABLE IF EXISTS `review`;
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
    KEY                   `idx_order_id` (`order_id`),
    KEY                   `idx_merchant_id` (`merchant_id`),
    KEY                   `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='评价表';

-- ========================================
-- 15. 聊天记录表 chat_message
-- ========================================
DROP TABLE IF EXISTS `chat_message`;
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
    KEY            `idx_sender_id` (`sender_id`),
    KEY            `idx_receiver_id` (`receiver_id`),
    KEY            `idx_order_id` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='聊天记录表';

-- ========================================
-- 16. 应急工单表 emergency_work_order
-- ========================================
DROP TABLE IF EXISTS `emergency_work_order`;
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
    KEY               `idx_order_id` (`order_id`),
    KEY               `idx_user_id` (`user_id`),
    KEY               `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='应急工单表';

-- ========================================
-- 基础测试数据（每表3-5行）
-- ========================================

-- 用户数据（6行）
INSERT INTO `user`
VALUES (1, 'admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7GAt6Z5EH', '13800000000', 'admin@petboard.com',
        NULL, 2, 1, NOW(), NOW()),
       (2, 'merchant001', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7GAt6Z5EH', '13800000001',
        'merchant1@petboard.com', NULL, 1, 1, NOW(), NOW()),
       (3, 'merchant002', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7GAt6Z5EH', '13800000002',
        'merchant2@petboard.com', NULL, 1, 1, NOW(), NOW()),
       (4, 'user001', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7GAt6Z5EH', '13800000003',
        'user1@petboard.com', NULL, 0, 1, NOW(), NOW()),
       (5, 'user002', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7GAt6Z5EH', '13800000004',
        'user2@petboard.com', NULL, 0, 1, NOW(), NOW()),
       (6, 'user003', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7GAt6Z5EH', '13800000005',
        'user3@petboard.com', NULL, 0, 1, NOW(), NOW());

-- 商家数据（3行）
INSERT INTO `merchant`
VALUES (1, 2, '萌宠乐园寄养中心', '专业宠物寄养服务，24小时监控', '91320500MA1XXXXX01', '阳光路88号', '江苏省', '苏州市',
        '姑苏区', '13800000001', 'https://example.com/shop/1.jpg', 3, 50, 88.00, 4.85, 128, 1, NULL, 1, 31.299379,
        120.619585, NOW(), NOW()),
       (2, 3, '爱宠之家', '温馨舒适的寄养环境', '91320500MA1XXXXX02', '星辰大道168号', '江苏省', '苏州市', '工业园区',
        '13800000002', 'https://example.com/shop/2.jpg', 3, 40, 78.00, 4.70, 86, 1, NULL, 1, 31.312345, 120.723456,
        NOW(), NOW()),
       (3, 4, '宠物天堂', '高端宠物寄养，专业护理团队', '91320500MA1XXXXX03', '花园街66号', '江苏省', '苏州市', '新区',
        '13800000003', 'https://example.com/shop/3.jpg', 3, 60, 98.00, 4.90, 205, 0, '待审核', 1, 31.287654, 120.587654,
        NOW(), NOW());

-- 宠物数据（6行）
INSERT INTO `pet`
VALUES (1, 4, '小白', 1, '英短蓝猫', 2.5, 0, 4.50, '性格温顺，喜欢安静', 1, '已接种狂犬疫苗、猫三联疫苗',
        'https://example.com/pet/1.jpg', 1, NOW(), NOW()),
       (2, 4, '豆豆', 2, '柯基犬', 1.5, 1, 10.50, '活泼好动，喜欢户外', 1, '已接种狂犬疫苗、犬五联疫苗',
        'https://example.com/pet/2.jpg', 1, NOW(), NOW()),
       (3, 5, '咪咪', 1, '布偶猫', 3.0, 0, 5.20, '温柔粘人，需要每天梳毛', 1, '已接种狂犬疫苗、猫三联疫苗',
        'https://example.com/pet/3.jpg', 1, NOW(), NOW()),
       (4, 5, '旺财', 2, '金毛犬', 4.0, 1, 28.00, '性格友善，喜欢游泳', 1, '已接种狂犬疫苗、犬八联疫苗',
        'https://example.com/pet/4.jpg', 1, NOW(), NOW()),
       (5, 6, '小黑', 2, '拉布拉多', 2.0, 1, 25.00, '聪明听话，训练有素', 0, '已接种狂犬疫苗、犬五联疫苗',
        'https://example.com/pet/5.jpg', 1, NOW(), NOW()),
       (6, 6, '花花', 1, '美短猫', 1.0, 0, 3.80, '活泼好动，好奇心强', 0, '已接种猫三联疫苗',
        'https://example.com/pet/6.jpg', 1, NOW(), NOW());

-- 员工数据（5行）
INSERT INTO `employee`
VALUES (1, 1, '张店长', '13900000001', '320500199001011234', 1, 3, 15, 1, '2024-01-15 09:00:00', NOW(), NOW()),
       (2, 1, '李护理', '13900000002', '320500199202021234', 2, 5, 12, 1, '2024-03-20 09:00:00', NOW(), NOW()),
       (3, 1, '王护理', '13900000003', '320500199303031234', 2, 4, 12, 1, '2024-05-10 09:00:00', NOW(), NOW()),
       (4, 2, '陈店长', '13900000006', '320500199101011234', 1, 2, 15, 1, '2024-02-01 09:00:00', NOW(), NOW()),
       (5, 2, '周护理', '13900000007', '320500199205051234', 2, 6, 12, 1, '2024-04-15 09:00:00', NOW(), NOW());

-- 笼舍数据（6行）
INSERT INTO `cage`
VALUES (1, 1, '标准猫笼A区', 1, 10, 7, 68.00, '独立空间，3层活动区', 'https://example.com/cage/1.jpg', 1, NOW(), NOW()),
       (2, 1, '豪华猫套房', 1, 5, 3, 128.00, '双层空间，带观景窗', 'https://example.com/cage/2.jpg', 1, NOW(), NOW()),
       (3, 1, '小型犬笼', 2, 8, 6, 78.00, '适合5kg以下小型犬', 'https://example.com/cage/3.jpg', 1, NOW(), NOW()),
       (4, 1, '中型犬笼', 3, 6, 4, 98.00, '适合5-15kg中型犬', 'https://example.com/cage/4.jpg', 1, NOW(), NOW()),
       (5, 2, '温馨猫笼', 1, 12, 10, 58.00, '温馨舒适，基础配置齐全', 'https://example.com/cage/5.jpg', 1, NOW(), NOW()),
       (6, 2, '标准犬笼', 2, 10, 8, 68.00, '标准配置，适合小型犬', 'https://example.com/cage/6.jpg', 1, NOW(), NOW());

-- 定价规则数据（5行）
INSERT INTO `pricing_rule`
VALUES (1, '春节溢价', 1, '2027-02-10', '2027-02-17', 1.50, '春节期间寄养价格上调50%', 1, NOW(), NOW()),
       (2, '国庆溢价', 1, '2026-10-01', '2026-10-07', 1.30, '国庆期间寄养价格上调30%', 1, NOW(), NOW()),
       (3, '长期寄养折扣（7天以上）', 2, NULL, NULL, 0.90, '寄养7天以上享9折优惠', 1, NOW(), NOW()),
       (4, '长期寄养折扣（15天以上）', 2, NULL, NULL, 0.85, '寄养15天以上享85折优惠', 1, NOW(), NOW()),
       (5, '银卡会员折扣', 3, NULL, NULL, 0.95, '银卡会员享95折', 1, NOW(), NOW());

-- 服务项目数据（6行）
INSERT INTO `service_item`
VALUES (1, 1, '猫咪标准寄养', '寄养', 68.00, '标准猫舍，每日喂食2次', 1, NOW(), NOW()),
       (2, 1, '猫咪豪华寄养', '寄养', 128.00, '豪华猫套房，每日喂食3次', 1, NOW(), NOW()),
       (3, 1, '小型犬寄养', '寄养', 78.00, '标准犬舍，每日遛狗3次', 1, NOW(), NOW()),
       (4, 1, '宠物接送服务', '接送', 50.00, '市区内上门接送', 1, NOW(), NOW()),
       (5, 2, '猫咪温馨寄养', '寄养', 58.00, '温馨猫舍，每日喂食2次', 1, NOW(), NOW()),
       (6, 2, '狗狗标准寄养', '寄养', 68.00, '标准犬舍，每日遛狗2次', 1, NOW(), NOW());

-- 订单数据（5行）
INSERT INTO `boarding_order`
VALUES (1001, 'ORD20260410001', 4, 1, 1, 1, '2026-04-10 10:00:00', '2026-04-15 18:00:00', 340.00, 3, 1, 1,
        'INS2026041000001', '猫咪比较胆小', NOW(), NOW()),
       (1002, 'ORD20260410002', 5, 1, 3, 2, '2026-04-10 10:00:00', '2026-04-13 18:00:00', 384.00, 3, 1, 0, NULL,
        '布偶猫需要每天梳毛', NOW(), NOW()),
       (1003, 'ORD20260418001', 4, 1, 2, 3, '2026-04-18 10:00:00', '2026-04-25 18:00:00', 546.00, 2, 1, 1,
        'INS2026041800001', '柯基犬需要多遛', NOW(), NOW()),
       (1004, 'ORD20260419001', 5, 2, 4, 6, '2026-04-19 10:00:00', '2026-04-22 18:00:00', 324.00, 2, 1, 0, NULL,
        '金毛犬食量大', NOW(), NOW()),
       (1005, 'ORD20260422001', 6, 1, 5, NULL, '2026-04-22 10:00:00', '2026-04-28 18:00:00', 768.00, 0, 0, 0, NULL,
        '拉布拉多需要游泳', NOW(), NOW());

-- 额外费用数据（5行）
INSERT INTO `extra_charge`
VALUES (1, 1001, 1, 200.00, '宠物感冒送医治疗', 'https://example.com/extra/1.jpg', 1, NOW(), NOW()),
       (2, 1001, 2, 60.00, '额外遛狗服务2次', NULL, 1, NOW(), NOW()),
       (3, 1003, 2, 60.00, '额外遛狗服务2次', NULL, 1, NOW(), NOW()),
       (4, 1003, 3, 100.00, '购买宠物玩具', 'https://example.com/extra/4.jpg', 0, NOW(), NOW()),
       (5, 1002, 2, 200.00, '额外高级美容服务', NULL, 2, NOW(), NOW());

-- 喂养记录数据（8行）
INSERT INTO `feeding_record`
VALUES (1, 1001, 1, '2026-04-11 08:00:00', '50g猫粮', 1, 'https://example.com/feeding/1.jpg', '食欲良好', NOW()),
       (2, 1001, 2, '2026-04-11 12:00:00', '50g猫粮', 1, NULL, NULL, NOW()),
       (3, 1001, 3, '2026-04-11 18:00:00', '60g猫粮', 1, NULL, '加餐了', NOW()),
       (4, 1001, 1, '2026-04-12 08:00:00', '50g猫粮', 2, NULL, '食欲一般', NOW()),
       (5, 1003, 1, '2026-04-18 08:00:00', '200g狗粮', 1, 'https://example.com/feeding/5.jpg', '食欲旺盛', NOW()),
       (6, 1003, 2, '2026-04-18 12:00:00', '200g狗粮', 1, NULL, NULL, NOW()),
       (7, 1003, 3, '2026-04-18 18:00:00', '250g狗粮', 1, NULL, '运动量大，加餐', NOW()),
       (8, 1004, 1, '2026-04-19 08:00:00', '300g狗粮', 1, NULL, NULL, NOW());

-- 健康检测数据（8行）
INSERT INTO `health_check_log`
VALUES (1, 1001, '2026-04-11 09:00:00', 38.5, 2, 1, 0, NULL, 'https://example.com/health/1.jpg', '李护理', NOW()),
       (2, 1001, '2026-04-12 09:00:00', 38.6, 2, 1, 0, NULL, 'https://example.com/health/2.jpg', '李护理', NOW()),
       (3, 1001, '2026-04-13 09:00:00', 39.2, 3, 2, 1, '体温偏高，精神萎靡', 'https://example.com/health/3.jpg',
        '王护理', NOW()),
       (4, 1001, '2026-04-14 09:00:00', 38.7, 2, 1, 0, NULL, 'https://example.com/health/4.jpg', '李护理', NOW()),
       (5, 1003, '2026-04-18 09:00:00', 38.9, 1, 1, 0, NULL, 'https://example.com/health/5.jpg', '李护理', NOW()),
       (6, 1003, '2026-04-19 09:00:00', 39.0, 1, 1, 0, NULL, 'https://example.com/health/6.jpg', '王护理', NOW()),
       (7, 1004, '2026-04-19 10:00:00', 39.0, 2, 1, 0, NULL, 'https://example.com/health/7.jpg', '周护理', NOW()),
       (8, 1004, '2026-04-20 10:00:00', 38.8, 2, 1, 0, NULL, 'https://example.com/health/8.jpg', '周护理', NOW());

-- 增值服务记录数据（8行）
INSERT INTO `bathing_record`
VALUES (1, 1001, '洗澡', '2026-04-12 14:00:00', 45, '全身洗浴，修剪指甲', 'https://example.com/service/1.jpg', '赵清洁',
        NOW()),
       (2, 1001, '遛玩', '2026-04-13 15:00:00', 30, '陪伴玩耍', 'https://example.com/service/2.jpg', '李护理', NOW()),
       (3, 1001, '美容', '2026-04-14 14:00:00', 60, '专业美容', 'https://example.com/service/3.jpg', '赵清洁', NOW()),
       (4, 1003, '遛玩', '2026-04-18 15:00:00', 40, '户外遛狗，接飞盘', 'https://example.com/service/4.jpg', '李护理',
        NOW()),
       (5, 1003, '遛玩', '2026-04-19 15:00:00', 45, '河边散步', 'https://example.com/service/5.jpg', '王护理', NOW()),
       (6, 1004, '洗澡', '2026-04-20 14:00:00', 60, '全身洗浴', 'https://example.com/service/6.jpg', '周护理', NOW()),
       (7, 1002, '洗澡', '2026-04-11 14:00:00', 50, '全身洗浴', 'https://example.com/service/7.jpg', '赵清洁', NOW()),
       (8, 1002, '美容', '2026-04-12 14:00:00', 70, '专业美容造型', 'https://example.com/service/8.jpg', '赵清洁',
        NOW());

-- 寄养看板数据（6行）
INSERT INTO `board`
VALUES (1, NULL, 4, '找猫咪寄养，国庆5天', '国庆出游，需要找人照顾英短蓝猫', 1, 0, '2026-10-01 09:00:00',
        '2026-10-06 18:00:00', 100.00, NULL, '江苏省', '苏州市', '姑苏区', NULL, NULL, 1, 256, 12, 0, 1, NULL, NOW(),
        NOW()),
       (2, NULL, 5, '找狗狗寄养，春节7天', '春节回老家，需要寄养金毛犬', 2, 0, '2027-02-10 09:00:00',
        '2027-02-17 18:00:00', 150.00, NULL, '江苏省', '苏州市', '工业园区', NULL, NULL, 1, 189, 8, 0, 1, NULL, NOW(),
        NOW()),
       (3, 2, NULL, '萌宠乐园春节接寄养订单', '春节期间正常营业，提前预订享9折', 3, 1, '2027-02-10 09:00:00',
        '2027-02-17 18:00:00', NULL, 128.00, '江苏省', '苏州市', '姑苏区', NULL, NULL, 1, 567, 35, 0, 1, NULL, NOW(),
        NOW()),
       (4, 1, NULL, '标准猫舍春节可预订', '春节仍有空位，欢迎预订', 1, 1, '2027-02-10 09:00:00', '2027-02-17 18:00:00',
        NULL, 68.00, '江苏省', '苏州市', '姑苏区', NULL, NULL, 1, 234, 18, 0, 1, NULL, NOW(), NOW()),
       (5, NULL, 6, '找拉布拉多寄养，周末2天', '周末出差，需要临时寄养', 2, 0, '2026-04-26 09:00:00',
        '2026-04-28 18:00:00', 130.00, NULL, '江苏省', '苏州市', '吴中区', NULL, NULL, 1, 98, 5, 0, 1, NULL, NOW(),
        NOW()),
       (6, NULL, 4, '找猫咪端午寄养3天', '端午节出游，需要照顾猫咪', 1, 0, '2026-06-12 09:00:00', '2026-06-15 18:00:00',
        80.00, NULL, '江苏省', '苏州市', '姑苏区', NULL, NULL, 1, 145, 7, 0, 0, '待审核', NOW(), NOW());

-- 评价数据（5行）
INSERT INTO `review`
VALUES (1, 1001, 4, 1, 5, 5, 5, 5, 0, '非常好的寄养体验！工作人员很专业', 'https://example.com/review/1.jpg',
        '感谢您的信任和支持！', NOW(), NOW()),
       (2, 1002, 5, 1, 5, 5, 5, 5, 0, '豪华猫套房真的很豪华，咪咪住得很开心', NULL, '谢谢好评！欢迎下次再来', NOW(),
        NOW()),
       (3, 1003, 4, 1, 4, 5, 4, 5, 0, '服务不错，就是价格有点贵', NULL, NULL, NOW(), NULL),
       (4, 1004, 5, 2, 5, 5, 5, 5, 0, '旺财在这里很开心，感谢照顾！', 'https://example.com/review/4.jpg',
        '旺财很乖，欢迎再来', NOW(), NOW()),
       (5, 1001, 4, 1, 5, 5, 5, 4, 1, '匿名评价：整体不错', NULL, NULL, NOW(), NULL);

-- 聊天记录数据（10行）
INSERT INTO `chat_message`
VALUES (1, 4, 2, 1001, 0, '你好，我的猫咪比较胆小', 1, NOW(), NOW(), NOW()),
       (2, 2, 4, 1001, 0, '好的，我们会特别照顾', 1, NOW(), NOW(), NOW()),
       (3, 4, 2, 1001, 0, '它喜欢吃猫条', 1, NOW(), NOW(), NOW()),
       (4, 5, 3, 1002, 0, '布偶猫需要每天梳毛', 1, NOW(), NOW(), NOW()),
       (5, 3, 5, 1002, 0, '没问题，我们有专业护理师', 1, NOW(), NOW(), NOW()),
       (6, 4, 2, 1003, 0, '柯基犬需要多遛几次', 1, NOW(), NOW(), NOW()),
       (7, 2, 4, 1003, 0, '每天遛3次，每次30分钟', 1, NOW(), NOW(), NOW()),
       (8, 5, 3, 1004, 0, '金毛犬食量比较大', 1, NOW(), NOW(), NOW()),
       (9, 3, 5, 1004, 0, '我们会准备充足的狗粮', 1, NOW(), NOW(), NOW()),
       (10, 4, 2, 1003, 1, 'https://example.com/chat/1.jpg', 1, NOW(), NULL, NOW());

-- 应急工单数据（5行）
INSERT INTO `emergency_work_order`
VALUES (1, 1001, 1, 4, 1, '宠物体温异常', '宠物体温39.2℃，精神萎靡，已送医', 'https://example.com/workorder/1.jpg', 2, 1,
        '已送医治疗，宠物已恢复健康', NOW(), NOW(), NOW()),
       (2, 1002, 1, 5, 2, '服务质量投诉', '承诺的每天梳毛没有做到', NULL, 1, NULL, NULL, NOW(), NOW(), NULL),
       (3, NULL, 1, 4, 3, '退款申请', '临时改变行程，申请取消订单', NULL, 2, 1, '同意退款', NOW(), NOW(), NOW()),
       (4, 1003, 1, 4, 4, '其他问题', '询问是否可以延长寄养时间', NULL, 0, NULL, NULL, NOW(), NOW(), NULL),
       (5, NULL, 2, 5, 1, '健康异常报告', '金毛犬轻微拉稀，已观察', 'https://example.com/workorder/5.jpg', 1, NULL, NULL,
        NOW(), NOW(), NULL);

-- 完成提示
SELECT '=== 数据库初始化完成！===' AS message;
SELECT '管理员账号: admin / admin123' AS tip;
SELECT '商家1账号: merchant001 / admin123' AS tip;
SELECT '商家2账号: merchant002 / admin123' AS tip;
SELECT '用户1账号: user001 / admin123' AS tip;
SELECT '用户2账号: user002 / admin123' AS tip;
SELECT '用户3账号: user003 / admin123' AS tip;
