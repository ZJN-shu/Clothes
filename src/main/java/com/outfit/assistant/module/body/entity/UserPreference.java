package com.outfit.assistant.module.body.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户风格偏好
 */
@Data
@TableName("user_preference")
public class UserPreference {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 用户ID */
    private Long userId;

    /** 喜欢的风格: 休闲/商务/甜美/运动/复古/极简/波西米亚...(逗号分隔) */
    private String stylePreferences;

    /** 不喜欢的风格 */
    private String styleAvoid;

    /** 喜欢的颜色(逗号分隔) */
    private String colorPreferences;

    /** 不喜欢的颜色 */
    private String colorAvoid;

    /** 常去的场合: office/daily/party/sport/date/travel(逗号分隔) */
    private String frequentOccasions;

    /** 是否关注时尚趋势: 0-否 1-是 */
    private Integer followTrend;

    /** 预算范围: low/mid/high/flexible */
    private String budgetRange;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
