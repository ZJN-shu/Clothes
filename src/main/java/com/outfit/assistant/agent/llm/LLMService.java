package com.outfit.assistant.agent.llm;

/**
 * LLM服务接口 —— 抽象AI模型调用
 *
 * 支持多种实现：OpenAI、通义千问、Claude等
 * MVP阶段可先用模拟实现
 */
public interface LLMService {

    /**
     * 发送消息并获取回复
     *
     * @param systemPrompt 系统提示词
     * @param userMessage  用户消息
     * @return LLM回复
     */
    String chat(String systemPrompt, String userMessage);

    /**
     * 发送消息（带历史）
     *
     * @param systemPrompt 系统提示词
     * @param messages     消息列表（alternating user/assistant）
     * @return LLM回复
     */
    String chatWithHistory(String systemPrompt, java.util.List<ChatMessage> messages);

    @lombok.Builder
    @lombok.Data
    class ChatMessage {
        private String role;    // "user" 或 "assistant"
        private String content;
    }
}
