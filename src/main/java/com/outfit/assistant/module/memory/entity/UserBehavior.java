package com.outfit.assistant.module.memory.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("user_behavior")
public class UserBehavior {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    /** browse / like / comment / favorite / create_post */
    private String behaviorType;

    /** post / tag */
    private String targetType;

    private Long targetId;

    /** 关联标签，逗号分隔 */
    private String tags;

    private BigDecimal weight;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
