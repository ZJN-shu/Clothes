package com.outfit.assistant.agent.llm;

import lombok.extern.slf4j.Slf4j;

import java.util.List;

/**
 * LLM模拟实现 —— 当API Key未配置时使用
 *
 * 返回预设的推荐结果，方便前端开发和演示
 */
@Slf4j
public class MockLLMService implements LLMService {

    private static final String SYSTEM_PROMPT_SAMPLE = "你是一个专业的穿搭助手。";

    @Override
    public String chat(String systemPrompt, String userMessage) {
        log.info("[MockLLM] systemPrompt={}, userMessage={}", systemPrompt, userMessage);
        return buildMockResponse(userMessage);
    }

    @Override
    public String chatWithHistory(String systemPrompt, List<ChatMessage> messages) {
        log.info("[MockLLM] systemPrompt={}, messages={}", systemPrompt, messages);
        String lastUserMsg = messages.stream()
                .filter(m -> "user".equals(m.getRole()))
                .reduce((first, second) -> second)
                .map(ChatMessage::getContent)
                .orElse("");
        return buildMockResponse(lastUserMsg);
    }

    private String buildMockResponse(String userMessage) {
        return """
                ## 今日穿搭推荐

                ### 整体建议
                根据今天的天气和场合，我推荐一套简约通勤风格的搭配。

                ### 推荐搭配
                1. **上装**：白色修身衬衫（干净利落，适合多种场合）
                2. **下装**：深蓝色直筒西裤（修饰腿型，显高显瘦）
                3. **外套**：卡其色风衣（轻薄保暖，提升气质）
                4. **鞋履**：黑色乐福鞋（舒适百搭，通勤首选）

                ### 推荐理由
                - 今日%d℃，温度适中，风衣厚度刚刚好
                - 白色+深蓝+卡其的配色方案经典不易出错
                - 整体风格简约大方，适合通勤+商务场合

                ### 小建议
                - 可以搭配一条浅色丝巾作为点缀
                - 携带一把折叠伞，预防午后阵雨

                你觉得这套搭配怎么样？需要调整吗？ 😊
                """.formatted(22); // 模拟温度
    }
}
