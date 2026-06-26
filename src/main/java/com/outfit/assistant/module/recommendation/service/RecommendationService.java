package com.outfit.assistant.module.recommendation.service;

import com.outfit.assistant.module.recommendation.dto.request.FeedbackRequest;
import com.outfit.assistant.module.recommendation.dto.request.RecommendationRequest;
import com.outfit.assistant.module.recommendation.dto.response.RecommendationResponse;

public interface RecommendationService {

    /**
     * 获取穿搭推荐（完整流程：规则引擎 + LLM Agent）
     */
    RecommendationResponse getRecommendation(Long userId, RecommendationRequest request);

    /**
     * 仅使用规则引擎获取推荐（无LLM，降级方案）
     */
    RecommendationResponse getRuleBasedRecommendation(Long userId, RecommendationRequest request);

    /**
     * 提交推荐反馈
     */
    void submitFeedback(FeedbackRequest request);
}
