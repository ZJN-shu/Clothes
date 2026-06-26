package com.outfit.assistant.module.recommendation.engine.rule;

import org.springframework.stereotype.Component;

/**
 * 温度规则 —— 根据温度过滤/推荐衣物
 *
 * 优先级 1（最先执行）
 */
@Component
public class TemperatureRule implements Rule {

    @Override
    public String name() {
        return "温度适配规则";
    }

    @Override
    public int priority() {
        return 1;
    }

    @Override
    public void evaluate(RuleContext context, RuleResult result) {
        Integer temp = context.getTemperature();
        if (temp == null) return;

        if (context.isCold()) {
            result.addReason("当前气温" + temp + "℃，天气寒冷，建议保暖为主");
            result.setTempRange(null, null);
        } else if (context.isHot()) {
            result.addReason("当前气温" + temp + "℃，天气炎热，建议清爽透气");
            result.setTempRange(null, null);
        } else if (context.isMild()) {
            result.addReason("当前气温" + temp + "℃，天气舒适，搭配选择较多");
        }

        // 雨天附加逻辑
        if (context.isRainy()) {
            result.addReason("今日有雨，建议携带雨具，避免易沾水材质");
        }
    }
}
