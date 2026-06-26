package com.outfit.assistant.module.memory.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("user_style_memory")
public class UserStyleMemory {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    /** 偏好标签，如 职场/校园/简约 */
    private String tag;

    /** 当前衰减后得分 */
    private BigDecimal score;

    /** 历史最高得分 */
    private BigDecimal peakScore;

    private LocalDateTime firstSeenAt;

    private LocalDateTime lastActiveAt;
}
