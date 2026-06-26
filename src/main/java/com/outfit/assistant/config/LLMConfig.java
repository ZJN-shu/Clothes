package com.outfit.assistant.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * LLM 配置
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "llm")
public class LLMConfig {

    /** API请求地址，默认通义千问 DashScope */
    private String baseUrl = "https://dashscope.aliyuncs.com/compatible-mode";

    /** API Key */
    private String apiKey = "";

    /** 模型名称 */
    private String model = "qwen-turbo";

    /** 是否已正确配置 */
    public boolean isConfigured() {
        return apiKey != null && !apiKey.isBlank();
    }
}
