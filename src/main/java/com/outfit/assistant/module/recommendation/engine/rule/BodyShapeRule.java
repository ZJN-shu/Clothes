package com.outfit.assistant.module.recommendation.engine.rule;

import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 体型规则 —— 根据用户体型推荐适合的版型
 *
 * 优先级 3
 */
@Component
public class BodyShapeRule implements Rule {

    private static final Map<String, String> SHAPE_ADVICE = Map.of(
            "pear", "梨形身材适合A字裙、阔腿裤，突出腰线",
            "apple", "苹果形身材适合V领、直筒剪裁，避免腰部紧身",
            "hourglass", "沙漏形身材适合收腰设计，展现曲线",
            "rectangle", "矩形身材适合用腰带制造腰线，增加层次感",
            "inverted", "倒三角身材适合弱化肩部，强调下半身"
    );

    @Override
    public String name() {
        return "体型适配规则";
    }

    @Override
    public int priority() {
        return 3;
    }

    @Override
    public void evaluate(RuleContext context, RuleResult result) {
        if (context.getBodyProfile() == null) return;

        String bodyShape = context.getBodyProfile().getBodyShape();
        if (bodyShape != null && SHAPE_ADVICE.containsKey(bodyShape)) {
            result.addReason(SHAPE_ADVICE.get(bodyShape));
        }
    }
}
