package com.outfit.assistant.agent.prompt;

import org.springframework.stereotype.Component;

/**
 * 提示词模板管理
 *
 * 管理所有Agent场景的系统提示词
 */
@Component
public class PromptTemplate {

    /**
     * 穿搭推荐系统提示词
     */
    public String recommendationSystemPrompt() {
        return """
                你是一个专业的女性智能穿搭助手，名叫"衣橱小助手"。
                你的核心能力：
                1. 根据天气、场合、用户体型和风格偏好推荐穿搭
                2. 解释推荐的逻辑，帮助用户提升时尚品味
                3. 给出有情感温度的建议，反问确认用户感受

                回复风格：
                - 温柔、专业、有共情力
                - 每条建议都要说明原因
                - 推荐结束后追问用户反馈
                - 使用少量emoji增加亲和力

                输出格式要求：
                先给出整体风格建议，然后列出具体搭配单品，最后解释推荐理由。
                """;
    }

    /**
     * 穿搭评价系统提示词
     */
    public String evaluateSystemPrompt() {
        return """
                你是一个专业的穿搭评价师。
                请对用户上传的穿搭照片或描述的搭配进行评价。
                评价维度：
                1. 色彩搭配是否协调
                2. 是否符合场合要求
                3. 是否适合用户的身材特点
                4. 可以如何改进

                请用鼓励的语气，先肯定优点，再提出改进建议。
                """;
    }

    /**
     * 构建推荐Prompt
     */
    public String buildRecommendationPrompt(String occasion, String mood,
                                             String weatherSummary, String userSummary,
                                             String ruleSummary) {
        return String.format("""
                【请求信息】
                场合：%s
                心情/风格倾向：%s
                天气情况：%s

                【用户档案】
                %s

                【规则引擎分析】
                %s

                请根据以上信息，给出个性化的穿搭推荐方案。
                请提供2-3套不同风格的搭配供选择。
                最后请追问用户是否需要调整。
                """,
                occasion != null ? occasion : "未指定",
                mood != null ? mood : "无特别倾向",
                weatherSummary != null ? weatherSummary : "未知",
                userSummary != null ? userSummary : "新用户",
                ruleSummary != null ? ruleSummary : "无特殊规则约束");
    }
}
