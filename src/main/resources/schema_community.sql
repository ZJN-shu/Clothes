-- ============================================================
-- 社区功能 - 数据库追加脚本
-- ============================================================

USE outfit_assistant;

-- ----------------------------
-- 8. 穿搭分享帖
-- ----------------------------
CREATE TABLE IF NOT EXISTS `post` (
    `id`              BIGINT        NOT NULL AUTO_INCREMENT,
    `user_id`         BIGINT        NOT NULL COMMENT '作者ID',
    `title`           VARCHAR(200)  DEFAULT NULL COMMENT '标题',
    `content`         TEXT          DEFAULT NULL COMMENT '正文',
    `images`          VARCHAR(2000) DEFAULT NULL COMMENT '图片列表(JSON数组)',
    `tags`            VARCHAR(200)  DEFAULT NULL COMMENT '标签(逗号分隔)',
    `view_count`      INT           DEFAULT 0 COMMENT '浏览量',
    `like_count`      INT           DEFAULT 0 COMMENT '点赞数',
    `comment_count`   INT           DEFAULT 0 COMMENT '评论数',
    `favorite_count`  INT           DEFAULT 0 COMMENT '收藏数',
    `status`          TINYINT       DEFAULT 1 COMMENT '状态: 0-草稿 1-已发布',
    `created_at`      DATETIME      DEFAULT CURRENT_TIMESTAMP,
    `updated_at`      DATETIME      DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted`         TINYINT       DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_created_at` (`created_at`),
    KEY `idx_tags` (`tags`(100))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='穿搭分享帖';

-- ----------------------------
-- 9. 点赞
-- ----------------------------
CREATE TABLE IF NOT EXISTS `post_like` (
    `id`            BIGINT   NOT NULL AUTO_INCREMENT,
    `user_id`       BIGINT   NOT NULL COMMENT '点赞用户',
    `post_id`       BIGINT   NOT NULL COMMENT '帖子ID',
    `created_at`    DATETIME DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_post` (`user_id`, `post_id`),
    KEY `idx_post_id` (`post_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='点赞';

-- ----------------------------
-- 10. 评论
-- ----------------------------
CREATE TABLE IF NOT EXISTS `post_comment` (
    `id`            BIGINT        NOT NULL AUTO_INCREMENT,
    `user_id`       BIGINT        NOT NULL COMMENT '评论用户',
    `post_id`       BIGINT        NOT NULL COMMENT '帖子ID',
    `content`       VARCHAR(1000) NOT NULL COMMENT '评论内容',
    `parent_id`     BIGINT        DEFAULT NULL COMMENT '回复目标评论ID',
    `created_at`    DATETIME      DEFAULT CURRENT_TIMESTAMP,
    `deleted`       TINYINT       DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_post_id` (`post_id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评论';

-- ----------------------------
-- 11. 收藏
-- ----------------------------
CREATE TABLE IF NOT EXISTS `post_favorite` (
    `id`            BIGINT   NOT NULL AUTO_INCREMENT,
    `user_id`       BIGINT   NOT NULL COMMENT '收藏用户',
    `post_id`       BIGINT   NOT NULL COMMENT '帖子ID',
    `created_at`    DATETIME DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_post_fav` (`user_id`, `post_id`),
    KEY `idx_post_id` (`post_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收藏';
