package com.outfit.assistant.module.body.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Schema(description = "体质信息请求")
public class BodyProfileRequest {

    @DecimalMin(value = "100", message = "身高不低于100cm")
    @DecimalMax(value = "230", message = "身高不超过230cm")
    @Schema(description = "身高(cm)", example = "165.0")
    private BigDecimal height;

    @DecimalMin(value = "30", message = "体重不低于30kg")
    @DecimalMax(value = "200", message = "体重不超过200kg")
    @Schema(description = "体重(kg)", example = "55.0")
    private BigDecimal weight;

    @Schema(description = "肩宽(cm)", example = "38.0")
    private BigDecimal shoulderWidth;

    @Schema(description = "腰围(cm)", example = "68.0")
    private BigDecimal waistline;

    @Schema(description = "臀围(cm)", example = "90.0")
    private BigDecimal hipSize;

    @Schema(description = "体型: pear-梨形 apple-苹果 hourglass-沙漏 rectangle-矩形 inverted-倒三角")
    private String bodyShape;

    @Schema(description = "测量日期")
    private LocalDate measureDate;

    @Schema(description = "身体状态备注")
    private String statusNote;
}
