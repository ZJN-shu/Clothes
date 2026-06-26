package com.outfit.assistant.module.recommendation.controller;

import com.outfit.assistant.common.result.Result;
import com.outfit.assistant.module.recommendation.dto.request.FeedbackRequest;
import com.outfit.assistant.module.recommendation.dto.request.RecommendationRequest;
import com.outfit.assistant.module.recommendation.dto.response.RecommendationResponse;
import com.outfit.assistant.module.recommendation.service.RecommendationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "穿搭推荐")
@RestController
@RequestMapping("/recommend")
@RequiredArgsConstructor
public class RecommendationController {

    private final RecommendationService recommendationService;

    @Operation(summary = "获取穿搭推荐（完整版）")
    @PostMapping("/{userId}")
    public Result<RecommendationResponse> getRecommendation(
            @PathVariable Long userId,
            @Valid @RequestBody RecommendationRequest request) {
        return Result.success(recommendationService.getRecommendation(userId, request));
    }

    @Operation(summary = "获取穿搭推荐（纯规则降级版）")
    @PostMapping("/{userId}/rule-only")
    public Result<RecommendationResponse> getRuleRecommendation(
            @PathVariable Long userId,
            @Valid @RequestBody RecommendationRequest request) {
        return Result.success(recommendationService.getRuleBasedRecommendation(userId, request));
    }

    @Operation(summary = "提交推荐反馈")
    @PostMapping("/feedback")
    public Result<Void> submitFeedback(@Valid @RequestBody FeedbackRequest request) {
        recommendationService.submitFeedback(request);
        return Result.success();
    }
}
