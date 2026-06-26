-- ============================================================
-- 智能穿搭助手 - 数据库初始化脚本
-- 数据库: outfit_assistant
-- ============================================================

CREATE DATABASE IF NOT EXISTS outfit_assistant
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE outfit_assistant;

-- ----------------------------
-- 1. 用户表
-- ----------------------------
CREATE TABLE IF NOT EXISTS `user` (
    `id`              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    `username`        VARCHAR(50)  DEFAULT NULL COMMENT '用户名（网页端登录用）',
    `password`        VARCHAR(255) DEFAULT NULL COMMENT '密码（BCrypt加密）',
    `login_type`      VARCHAR(10)  DEFAULT 'web' COMMENT '登录类型: web-网页 wechat-微信',
    `open_id`         VARCHAR(64)  DEFAULT NULL COMMENT '微信openId',
    `union_id`        VARCHAR(64)  DEFAULT NULL COMMENT '微信unionId',
    `nickname`        VARCHAR(50)  DEFAULT '' COMMENT '昵称',
    `avatar_url`      VARCHAR(512) DEFAULT NULL COMMENT '头像URL',
    `phone`           VARCHAR(20)  DEFAULT NULL COMMENT '手机号',
    `gender`          TINYINT      DEFAULT 0 COMMENT '性别: 0-未知 1-男 2-女',
    `city`            VARCHAR(50)  DEFAULT NULL COMMENT '所在城市',
    `status`          TINYINT      DEFAULT 0 COMMENT '状态: 0-正常 1-禁用',
    `last_login_time` DATETIME     DEFAULT NULL COMMENT '最后登录时间',
    `created_at`      DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`      DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`         TINYINT      DEFAULT 0 COMMENT '逻辑删除: 0-未删 1-已删',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`),
    UNIQUE KEY `uk_open_id` (`open_id`),
    KEY `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ----------------------------
-- 2. 衣物分类表
-- ----------------------------
CREATE TABLE IF NOT EXISTS `clothing_category` (
    `id`            INT          NOT NULL AUTO_INCREMENT COMMENT '分类ID',
    `name`          VARCHAR(20)  NOT NULL COMMENT '分类名称',
    `parent_id`     INT          DEFAULT 0 COMMENT '父分类ID',
    `sort_order`    INT          DEFAULT 0 COMMENT '排序号',
    `icon_url`      VARCHAR(512) DEFAULT NULL COMMENT '分类图标',
    `created_at`    DATETIME     DEFAULT CURRENT_TIMESTAMP,
    `updated_at`    DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='衣物分类表';

-- ----------------------------
-- 3. 衣物单品表
-- ----------------------------
CREATE TABLE IF NOT EXISTS `clothing_item` (
    `id`              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '衣物ID',
    `user_id`         BIGINT       NOT NULL COMMENT '所属用户',
    `name`            VARCHAR(100) NOT NULL COMMENT '衣物名称',
    `category_id`     INT          NOT NULL COMMENT '分类ID',
    `brand`           VARCHAR(100) DEFAULT NULL COMMENT '品牌',
    `color`           VARCHAR(10)  DEFAULT NULL COMMENT '颜色(十六进制)',
    `color_name`      VARCHAR(20)  DEFAULT NULL COMMENT '颜色名称',
    `material`        VARCHAR(50)  DEFAULT NULL COMMENT '材质',
    `style_tags`      VARCHAR(200) DEFAULT NULL COMMENT '风格标签(逗号分隔)',
    `season`          TINYINT      DEFAULT 0 COMMENT '适用季节: 1-春 2-夏 3-秋 4-冬 0-四季',
    `price`           DECIMAL(10,2) DEFAULT NULL COMMENT '购买价格(元)',
    `purchase_date`   DATE         DEFAULT NULL COMMENT '购买日期',
    `image_url`       VARCHAR(512) DEFAULT NULL COMMENT '图片URL',
    `description`     VARCHAR(500) DEFAULT NULL COMMENT '描述/备注',
    `wear_count`      INT          DEFAULT 0 COMMENT '穿着次数',
    `favorite_level`  TINYINT      DEFAULT 3 COMMENT '喜爱指数 1-5',
    `status`          TINYINT      DEFAULT 0 COMMENT '状态: 0-在柜 1-丢弃 2-捐赠 3-暂存',
    `created_at`      DATETIME     DEFAULT CURRENT_TIMESTAMP,
    `updated_at`      DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted`         TINYINT      DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_category` (`category_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='衣物单品表';

-- ----------------------------
-- 4. 体质信息表（支持时间维度追踪）
-- ----------------------------
CREATE TABLE IF NOT EXISTS `body_profile` (
    `id`              BIGINT       NOT NULL AUTO_INCREMENT,
    `user_id`         BIGINT       NOT NULL COMMENT '用户ID',
    `height`          DECIMAL(5,1) DEFAULT NULL COMMENT '身高(cm)',
    `weight`          DECIMAL(5,1) DEFAULT NULL COMMENT '体重(kg)',
    `shoulder_width`  DECIMAL(5,1) DEFAULT NULL COMMENT '肩宽(cm)',
    `waistline`       DECIMAL(5,1) DEFAULT NULL COMMENT '腰围(cm)',
    `hip_size`        DECIMAL(5,1) DEFAULT NULL COMMENT '臀围(cm)',
    `body_shape`      VARCHAR(20)  DEFAULT NULL COMMENT '体型: pear/apple/hourglass/rectangle/inverted',
    `measure_date`    DATE         DEFAULT NULL COMMENT '测量日期',
    `status_note`     VARCHAR(200) DEFAULT NULL COMMENT '身体状态备注',
    `created_at`      DATETIME     DEFAULT CURRENT_TIMESTAMP,
    `updated_at`      DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_measure_date` (`measure_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='体质信息表';

-- ----------------------------
-- 5. 用户风格偏好表
-- ----------------------------
CREATE TABLE IF NOT EXISTS `user_preference` (
    `id`                  BIGINT       NOT NULL AUTO_INCREMENT,
    `user_id`             BIGINT       NOT NULL COMMENT '用户ID',
    `style_preferences`   VARCHAR(500) DEFAULT NULL COMMENT '喜欢的风格(逗号分隔)',
    `style_avoid`         VARCHAR(200) DEFAULT NULL COMMENT '不喜欢的风格',
    `color_preferences`   VARCHAR(200) DEFAULT NULL COMMENT '喜欢的颜色(逗号分隔)',
    `color_avoid`         VARCHAR(200) DEFAULT NULL COMMENT '不喜欢的颜色',
    `frequent_occasions`  VARCHAR(200) DEFAULT NULL COMMENT '常去的场合(逗号分隔)',
    `follow_trend`        TINYINT      DEFAULT 0 COMMENT '是否关注时尚趋势',
    `budget_range`        VARCHAR(20)  DEFAULT NULL COMMENT '预算范围',
    `created_at`          DATETIME     DEFAULT CURRENT_TIMESTAMP,
    `updated_at`          DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户风格偏好表';

-- ----------------------------
-- 6. 推荐记录表
-- ----------------------------
CREATE TABLE IF NOT EXISTS `recommendation_record` (
    `id`              BIGINT       NOT NULL AUTO_INCREMENT,
    `user_id`         BIGINT       NOT NULL COMMENT '用户ID',
    `occasion`        VARCHAR(50)  DEFAULT NULL COMMENT '请求场合',
    `weather_desc`    VARCHAR(100) DEFAULT NULL COMMENT '天气描述',
    `temperature`     INT          DEFAULT NULL COMMENT '当前温度',
    `result_json`     TEXT         DEFAULT NULL COMMENT '推荐结果(JSON)',
    `mode`            VARCHAR(10)  DEFAULT 'hybrid' COMMENT '推荐模式: rule/llm/hybrid',
    `feedback`        TINYINT      DEFAULT 0 COMMENT '用户反馈: 0-未反馈 1-喜欢 2-不喜欢',
    `created_at`      DATETIME     DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='推荐记录表';

-- ----------------------------
-- 7. 时尚资讯表
-- ----------------------------
CREATE TABLE IF NOT EXISTS `fashion_news` (
    `id`              BIGINT       NOT NULL AUTO_INCREMENT,
    `title`           VARCHAR(200) NOT NULL COMMENT '标题',
    `summary`         VARCHAR(500) DEFAULT NULL COMMENT '摘要',
    `content`         TEXT         DEFAULT NULL COMMENT '内容',
    `cover_image`     VARCHAR(512) DEFAULT NULL COMMENT '封面图',
    `source_type`     VARCHAR(20)  DEFAULT NULL COMMENT '来源类型: runway/trend/brand/discount',
    `source_name`     VARCHAR(100) DEFAULT NULL COMMENT '来源名称',
    `source_url`      VARCHAR(512) DEFAULT NULL COMMENT '原文链接',
    `tags`            VARCHAR(200) DEFAULT NULL COMMENT '标签(逗号分隔)',
    `view_count`      INT          DEFAULT 0 COMMENT '浏览量',
    `status`          TINYINT      DEFAULT 0 COMMENT '状态: 0-草稿 1-已发布',
    `publish_time`    DATETIME     DEFAULT NULL COMMENT '发布时间',
    `created_at`      DATETIME     DEFAULT CURRENT_TIMESTAMP,
    `updated_at`      DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted`         TINYINT      DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_source_type` (`source_type`),
    KEY `idx_publish_time` (`publish_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='时尚资讯表';

-- ----------------------------
-- 初始化分类数据
-- ----------------------------
INSERT INTO `clothing_category` (`id`, `name`, `parent_id`, `sort_order`) VALUES
(1, '外套', 0, 1),
(2, '上衣', 0, 2),
(3, '裤装', 0, 3),
(4, '裙装', 0, 4),
(5, '鞋履', 0, 5),
(6, '配饰', 0, 6),
(7, '包袋', 0, 7),
(8, '其他', 0, 8);
