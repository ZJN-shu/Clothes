package com.outfit.assistant.module.fashion.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 时尚资讯
 */
@Data
@TableName("fashion_news")
public class FashionNews {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 标题 */
    private String title;

    /** 摘要 */
    private String summary;

    /** 内容(富文本/Markdown) */
    private String content;

    /** 封面图 */
    private String coverImage;

    /** 来源: runway-秀场 trend-趋势 brand-品牌 discount-折扣 */
    private String sourceType;

    /** 来源名称 */
    private String sourceName;

    /** 原文链接 */
    private String sourceUrl;

    /** 标签(逗号分隔) */
    private String tags;

    /** 浏览量 */
    private Integer viewCount;

    /** 状态: 0-草稿 1-已发布 */
    private Integer status;

    /** 发布时间 */
    private LocalDateTime publishTime;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    @TableLogic
    private Integer deleted;
}
