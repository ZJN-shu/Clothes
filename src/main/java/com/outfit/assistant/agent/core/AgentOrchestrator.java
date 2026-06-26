package com.outfit.assistant.agent.core;

import cn.hutool.core.util.StrUtil;
import com.outfit.assistant.agent.core.ContextBuilder.AgentContext;
import com.outfit.assistant.agent.llm.LLMService;
import com.outfit.assistant.agent.llm.LLMServiceFactory;
import com.outfit.assistant.agent.prompt.PromptTemplate;
import com.outfit.assistant.module.memory.service.UserMemoryService;
import com.outfit.assistant.module.recommendation.engine.HybridEngine;
import com.outfit.assistant.module.recommendation.engine.rule.RuleContext;
import com.outfit.assistant.module.weather.dto.WeatherVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Agent 编排器 —— 系统的"大脑"
 *
 * 工作流程：
 * 1. 用户输入 → 2. 收集上下文 → 3. 规则引擎兜底 → 4. LLM出彩 → 5. 带记忆输出
 *
 * 记忆系统：自动学习用户点赞/浏览/评论的标签偏好，随时间衰减，
 * 确保推荐与用户当前风格一致（如2024校园→2026职场会自动过渡）
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AgentOrchestrator {

    private final ContextBuilder contextBuilder;
    private final HybridEngine hybridEngine;
    private final PromptTemplate promptTemplate;
    private final LLMServiceFactory llmFactory;
    private final UserMemoryService userMemoryService;

    /**
     * 处理穿搭推荐请求（完整Agent流程）
     */
    public AgentResponse processRecommendation(Long userId, String occasion,
                                                String mood, WeatherVO weather,
                                                Integer temperature) {
        log.info("Agent开始处理推荐请求: userId={}, occasion={}", userId, occasion);

        AgentContext context = contextBuilder.build(userId);

        RuleContext ruleContext = RuleContext.builder()
                .userId(userId)
                .occasion(occasion)
                .mood(mood)
                .temperature(weather != null ? weather.getTemp() : temperature)
                .weatherCondition(weather != null ? weather.getConditionDesc() : null)
                .wardrobeItems(context.getWardrobe())
                .bodyProfile(context.getBodyProfile())
                .preference(context.getPreference())
                .build();

        HybridEngine.EngineResult engineResult = hybridEngine.recommend(ruleContext);

        // 注入记忆偏好
        String memoryContext = buildMemoryContext(userId);

        String llmSuggestion = callLLM(occasion, mood, weather, context, engineResult, memoryContext);

        return AgentResponse.builder()
                .llmSuggestion(llmSuggestion)
                .ruleSummary(engineResult.getReasons())
                .weatherSummary(weather != null
                        ? String.format("%d℃ %s", weather.getTemp(), weather.getConditionDesc())
                        : "天气信息未知")
                .userSummary(context.toSummary())
                .memorySummary(memoryContext)
                .followUpQuestion("这套搭配你感觉如何？需要我调整风格或者换一件单品吗？")
                .build();
    }

    public AgentResponse processChat(Long userId, String userMessage) {
        LLMService llm = llmFactory.getService();

        String memoryContext = buildMemoryContext(userId);
        String systemPrompt = "你是一个温暖的穿搭助手，可以闲聊也可以给穿搭建议。\n\n"
                + "关于用户的记忆：\n" + memoryContext;

        String response = llm.chat(systemPrompt, userMessage);

        return AgentResponse.builder()
                .llmSuggestion(response != null ? response : "抱歉，我现在状态不太好，请稍后再试吧~")
                .memorySummary(memoryContext)
                .build();
    }

    /**
     * 构建记忆上下文——告诉LLM用户近期的风格偏好趋势
     */
    private String buildMemoryContext(Long userId) {
        List<UserMemoryService.PreferenceEntry> prefs = userMemoryService.getCurrentPreferences(userId);
        if (prefs == null || prefs.isEmpty()) {
            return "（新用户，暂无偏好数据）";
        }

        String topTags = prefs.stream()
                .limit(5)
                .map(p -> String.format("%s(得分:%.1f)", p.tag, p.score))
                .collect(Collectors.joining(", "));

        // 获取历程信息（看风格是否变了）
        List<UserMemoryService.PreferenceTimeline> timeline = userMemoryService.getPreferenceTimeline(userId);
        String journey = timeline.stream()
                .filter(t -> !t.isActive) // 只提已过时的风格变化
                .map(t -> String.format("曾喜欢「%s」(%s)", t.tag, t.lastActiveMonth))
                .collect(Collectors.joining("，"));
        String journeyText = StrUtil.isNotBlank(journey) ? "（用户风格变迁：" + journey + "）" : "";

        return String.format(
                "当前偏好趋势（按得分降序）：%s\n%s",
                topTags, journeyText
        );
    }

    private String callLLM(String occasion, String mood, WeatherVO weather,
                            AgentContext context, HybridEngine.EngineResult engineResult,
                            String memoryContext) {
        LLMService llm = llmFactory.getService();

        String systemPrompt = promptTemplate.recommendationSystemPrompt()
                + "\n\n## 用户记忆（偏好学习系统自动生成，时间衰减已应用）\n"
                + memoryContext
                + "\n\n请优先参考用户当前偏好趋势进行推荐，同时留意风格变迁信息。";

        String weatherSummary = weather != null
                ? String.format("%d℃ %s", weather.getTemp(), weather.getConditionDesc())
                : "未知";

        String userPrompt = promptTemplate.buildRecommendationPrompt(
                occasion, mood, weatherSummary,
                context.toSummary(), engineResult.getReasons());

        String suggestion = llm.chat(systemPrompt, userPrompt);

        if (StrUtil.isBlank(suggestion)) {
            log.warn("LLM返回为空，使用规则引擎结果降级");
            suggestion = buildFallbackSuggestion(occasion, weather);
        }

        return suggestion;
    }

    private String buildFallbackSuggestion(String occasion, WeatherVO weather) {
        // ... same as before ...
        StringBuilder sb = new StringBuilder();
        sb.append("## 今日推荐\n\n");
        sb.append("根据当前条件，建议选择简约得体的搭配。\n\n");
        if (weather != null) {
            Integer temp = weather.getTemp();
            if (temp != null && temp <= 10) sb.append("**保暖建议**：天气较冷，建议穿外套保暖。\n");
            else if (temp != null && temp >= 28) sb.append("**清凉建议**：天气炎热，选择轻薄透气的材质。\n");
        }
        if (occasion != null) sb.append("**场合提示**：").append(occasion).append("场合建议以简洁大方为主。\n");
        sb.append("\n请先从衣柜中添加衣物，我可以为你生成更精准的搭配建议！");
        return sb.toString();
    }

    @lombok.Builder
    @lombok.Data
    public static class AgentResponse {
        private String llmSuggestion;
        private String ruleSummary;
        private String weatherSummary;
        private String userSummary;
        private String memorySummary;
        private String followUpQuestion;
    }
}
