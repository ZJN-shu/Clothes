package com.outfit.assistant.module.recommendation.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
@Schema(description = "穿搭推荐响应")
public class RecommendationResponse {

    @Schema(description = "推荐标题")
    private String title;

    @Schema(description = "推荐理由(Agent解释)")
    private String explanation;

    @Schema(description = "穿搭建议列表(多套)")
    private List<OutfitVO> outfits;

    @Schema(description = "推荐模式: rule/llm/hybrid")
    private String mode;

    @Schema(description = "反问确认问题(Agent追问)")
    private String followUpQuestion;

    @Schema(description = "当前天气信息")
    private String weatherSummary;
}
