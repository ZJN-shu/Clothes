package com.outfit.assistant.agent.llm;

import com.outfit.assistant.config.LLMConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

/**
 * LLM服务工厂 —— 根据配置创建对应实现
 *
 * 支持任何 OpenAI API 格式的模型（通义千问、DeepSeek、GPT 等）
 * 配置项在 application.yml 的 llm 节点下
 * 未配置 API Key 时自动使用模拟实现
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class LLMServiceFactory {

    private final RestTemplate restTemplate;
    private final LLMConfig llmConfig;

    /**
     * 获取LLM服务实例
     */
    public LLMService getService() {
        if (!llmConfig.isConfigured()) {
            log.warn("LLM未配置（llm.api-key），使用模拟实现。详见：README");
            return new MockLLMService();
        }
        log.info("LLM已配置: baseUrl={}, model={}", llmConfig.getBaseUrl(), llmConfig.getModel());
        return new OpenAIService(
                restTemplate,
                llmConfig.getBaseUrl(),
                llmConfig.getApiKey(),
                llmConfig.getModel()
        );
    }
}
