package com.outfit.assistant.module.body.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 用户体质信息（支持时间维度追踪）
 */
@Data
@TableName("body_profile")
public class BodyProfile {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 用户ID */
    private Long userId;

    /** 身高(cm) */
    private BigDecimal height;

    /** 体重(kg) */
    private BigDecimal weight;

    /** 肩宽(cm) */
    private BigDecimal shoulderWidth;

    /** 腰围(cm) */
    private BigDecimal waistline;

    /** 臀围(cm) */
    private BigDecimal hipSize;

    /** 体型: pear-梨形 apple-苹果 hourglass-沙漏 rectangle-矩形 inverted-倒三角 */
    private String bodyShape;

    /** 测量日期 */
    private LocalDate measureDate;

    /** 身体状态备注(如: 近期浮肿/增肌期/减脂期) */
    private String statusNote;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
