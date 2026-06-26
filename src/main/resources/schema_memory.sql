-- ============================================================
-- 用户记忆系统 - 数据库追加脚本
-- ============================================================

USE outfit_assistant;

-- ----------------------------
-- 12. 用户行为日志
-- ----------------------------
CREATE TABLE IF NOT EXISTS `user_behavior` (
    `id`              BIGINT        NOT NULL AUTO_INCREMENT,
    `user_id`         BIGINT        NOT NULL COMMENT '用户ID',
    `behavior_type`   VARCHAR(20)   NOT NULL COMMENT '行为类型: browse/like/comment/favorite/create_post',
    `target_type`     VARCHAR(20)   NOT NULL COMMENT '目标类型: post/tag',
    `target_id`       BIGINT        DEFAULT NULL COMMENT '目标ID',
    `tags`            VARCHAR(500)  DEFAULT NULL COMMENT '关联标签(逗号分隔)',
    `weight`          DECIMAL(5,2)  NOT NULL DEFAULT 1.0 COMMENT '行为权重',
    `created_at`      DATETIME      DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_user_time` (`user_id`, `created_at`),
    KEY `idx_user_type` (`user_id`, `behavior_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户行为日志';

-- ----------------------------
-- 13. 用户偏好画像（含时间衰减）
-- ----------------------------
CREATE TABLE IF NOT EXISTS `user_style_memory` (
    `id`              BIGINT        NOT NULL AUTO_INCREMENT,
    `user_id`         BIGINT        NOT NULL COMMENT '用户ID',
    `tag`             VARCHAR(50)   NOT NULL COMMENT '偏好标签',
    `score`           DECIMAL(10,4) NOT NULL DEFAULT 0 COMMENT '当前衰减后得分',
    `peak_score`      DECIMAL(10,4) NOT NULL DEFAULT 0 COMMENT '历史最高得分',
    `first_seen_at`   DATETIME      DEFAULT CURRENT_TIMESTAMP COMMENT '首次出现',
    `last_active_at`  DATETIME      DEFAULT CURRENT_TIMESTAMP COMMENT '最近活跃',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_tag` (`user_id`, `tag`),
    KEY `idx_user_score` (`user_id`, `score` DESC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户偏好画像';
