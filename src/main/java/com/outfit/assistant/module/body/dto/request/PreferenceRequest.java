package com.outfit.assistant.module.body.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "风格偏好请求")
public class PreferenceRequest {

    @Schema(description = "喜欢的风格(逗号分隔)", example = "休闲,简约,复古")
    private String stylePreferences;

    @Schema(description = "不喜欢的风格", example = "过于花哨")
    private String styleAvoid;

    @Schema(description = "喜欢的颜色(逗号分隔)", example = "黑色,白色,蓝色")
    private String colorPreferences;

    @Schema(description = "不喜欢的颜色", example = "粉色,紫色")
    private String colorAvoid;

    @Schema(description = "常去的场合", example = "office,daily,date")
    private String frequentOccasions;

    @Schema(description = "是否关注时尚趋势: 0-否 1-是")
    private Integer followTrend;

    @Schema(description = "预算范围: low/mid/high/flexible")
    private String budgetRange;
}
