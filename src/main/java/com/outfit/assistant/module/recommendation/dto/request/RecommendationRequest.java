package com.outfit.assistant.module.recommendation.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "穿搭推荐请求")
public class RecommendationRequest {

    @NotBlank(message = "场合不能为空")
    @Schema(description = "场合", example = "商务会议", allowableValues = {"日常通勤", "商务会议", "约会", "运动", "聚会", "旅行", "面试"})
    private String occasion;

    @Schema(description = "心情/风格倾向", example = "想穿得温柔一些")
    private String mood;

    @Schema(description = "城市ID(用于获取天气)")
    private String cityId;

    @Schema(description = "城市名")
    private String cityName;

    @Schema(description = "手动指定的温度(覆盖天气API)")
    private Integer temperature;
}
