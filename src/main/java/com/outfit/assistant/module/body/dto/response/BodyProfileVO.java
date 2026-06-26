package com.outfit.assistant.module.body.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@Schema(description = "体质信息VO")
public class BodyProfileVO {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "身高(cm)")
    private BigDecimal height;

    @Schema(description = "体重(kg)")
    private BigDecimal weight;

    @Schema(description = "肩宽(cm)")
    private BigDecimal shoulderWidth;

    @Schema(description = "腰围(cm)")
    private BigDecimal waistline;

    @Schema(description = "臀围(cm)")
    private BigDecimal hipSize;

    @Schema(description = "体型")
    private String bodyShape;

    @Schema(description = "体型中文名")
    private String bodyShapeLabel;

    @Schema(description = "测量日期")
    private LocalDate measureDate;

    @Schema(description = "身体状态备注")
    private String statusNote;

    @Schema(description = "BMI值")
    private BigDecimal bmi;

    @Schema(description = "创建时间")
    private LocalDateTime createdAt;
}
