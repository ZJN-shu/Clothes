package com.outfit.assistant.module.body.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
@Schema(description = "偏好信息VO")
public class PreferenceVO {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "喜欢的风格")
    private String stylePreferences;

    @Schema(description = "不喜欢的风格")
    private String styleAvoid;

    @Schema(description = "喜欢的颜色")
    private String colorPreferences;

    @Schema(description = "不喜欢的颜色")
    private String colorAvoid;

    @Schema(description = "常去的场合")
    private String frequentOccasions;

    @Schema(description = "是否关注时尚趋势")
    private Integer followTrend;

    @Schema(description = "预算范围")
    private String budgetRange;

    @Schema(description = "创建时间")
    private LocalDateTime createdAt;
}
