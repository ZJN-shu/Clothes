package com.outfit.assistant.module.recommendation.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 推荐记录
 */
@Data
@TableName("recommendation_record")
public class RecommendationRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 用户ID */
    private Long userId;

    /** 请求的场合 */
    private String occasion;

    /** 请求时的天气描述 */
    private String weatherDesc;

    /** 当前温度 */
    private Integer temperature;

    /** 推荐结果(JSON) */
    private String resultJson;

    /** 推荐模式: rule-规则 LLM-大模型 hybrid-混合 */
    private String mode;

    /** 用户反馈: 0-未反馈 1-喜欢 2-不喜欢 */
    private Integer feedback;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
