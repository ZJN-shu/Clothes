package com.outfit.assistant.module.recommendation.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "推荐反馈请求")
public class FeedbackRequest {

    @NotNull(message = "推荐记录ID不能为空")
    @Schema(description = "推荐记录ID")
    private Long recordId;

    @NotNull(message = "反馈不能为空")
    @Schema(description = "反馈: 1-喜欢 2-不喜欢")
    private Integer feedback;

    @Schema(description = "反馈备注")
    private String comment;
}
