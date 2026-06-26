package com.outfit.assistant.module.recommendation.engine.rule;

import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 场合规则 —— 根据场合给出着装建议
 *
 * 优先级 2
 */
@Component
public class OccasionRule implements Rule {

    private static final Map<String, OccasionDressCode> DRESS_CODES = Map.ofEntries(
            Map.entry("日常通勤", new OccasionDressCode("简约通勤", "整洁得体，以舒适为主", "business_casual")),
            Map.entry("商务会议", new OccasionDressCode("商务正式", "正式商务着装，体现专业感", "formal")),
            Map.entry("约会", new OccasionDressCode("约会穿搭", "温柔有魅力，展现个人风格", "romantic")),
            Map.entry("运动", new OccasionDressCode("运动休闲", "舒适透气，便于活动", "sportswear")),
            Map.entry("聚会", new OccasionDressCode("派对穿搭", "可以尝试稍微大胆时尚的搭配", "party")),
            Map.entry("旅行", new OccasionDressCode("旅行穿搭", "舒适耐穿，适合长时间行走", "travel")),
            Map.entry("面试", new OccasionDressCode("面试着装", "整洁正式，留下好印象", "interview"))
    );

    @Override
    public String name() {
        return "场合着装规则";
    }

    @Override
    public int priority() {
        return 2;
    }

    @Override
    public void evaluate(RuleContext context, RuleResult result) {
        if (context.getOccasion() == null) return;

        OccasionDressCode code = DRESS_CODES.get(context.getOccasion());
        if (code != null) {
            result.addReason(String.format("今日场合「%s」：%s", context.getOccasion(), code.tip()));
            // 将风格标签传递给结果
            result.setForcedConclusion(code.styleTag());
        }
    }

    private record OccasionDressCode(String name, String tip, String styleTag) {}
}
