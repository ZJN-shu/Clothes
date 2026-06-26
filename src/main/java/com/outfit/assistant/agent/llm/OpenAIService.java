package com.outfit.assistant.agent.llm;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;

/**
 * OpenAI API 实现
 * 兼容任何实现了 OpenAI API 格式的服务（包括通义千问、DeepSeek 等）
 */
@Slf4j
public class OpenAIService implements LLMService {

    private final RestTemplate restTemplate;
    private final String apiUrl;
    private final String apiKey;
    private final String model;

    public OpenAIService(RestTemplate restTemplate, String baseUrl, String apiKey, String model) {
        this.restTemplate = restTemplate;
        this.apiUrl = baseUrl + "/v1/chat/completions";
        this.apiKey = apiKey;
        this.model = model;
    }

    @Override
    public String chat(String systemPrompt, String userMessage) {
        List<JSONObject> messages = new ArrayList<>();

        JSONObject system = new JSONObject();
        system.put("role", "system");
        system.put("content", systemPrompt);
        messages.add(system);

        JSONObject user = new JSONObject();
        user.put("role", "user");
        user.put("content", userMessage);
        messages.add(user);

        return callAPI(messages);
    }

    @Override
    public String chatWithHistory(String systemPrompt, List<ChatMessage> messages) {
        List<JSONObject> apiMessages = new ArrayList<>();

        JSONObject system = new JSONObject();
        system.put("role", "system");
        system.put("content", systemPrompt);
        apiMessages.add(system);

        for (ChatMessage msg : messages) {
            JSONObject m = new JSONObject();
            m.put("role", msg.getRole());
            m.put("content", msg.getContent());
            apiMessages.add(m);
        }

        return callAPI(apiMessages);
    }

    private String callAPI(List<JSONObject> messages) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(apiKey);

            JSONObject body = new JSONObject();
            body.put("model", model);
            body.put("messages", messages);
            body.put("temperature", 0.7);
            body.put("max_tokens", 2000);

            HttpEntity<String> request = new HttpEntity<>(body.toJSONString(), headers);
            ResponseEntity<String> response = restTemplate.exchange(
                    apiUrl, HttpMethod.POST, request, String.class);

            if (response.getBody() != null) {
                JSONObject result = JSON.parseObject(response.getBody());
                JSONArray choices = result.getJSONArray("choices");
                if (choices != null && !choices.isEmpty()) {
                    JSONObject message = choices.getJSONObject(0).getJSONObject("message");
                    return message.getString("content");
                }
            }
        } catch (Exception e) {
            log.error("调用LLM API失败: {}", e.getMessage());
        }
        return null;
    }
}
