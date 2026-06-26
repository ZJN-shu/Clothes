package com.outfit.assistant.module.recommendation.engine.rule;

import cn.hutool.core.util.StrUtil;
import org.springframework.stereotype.Component;

/**
 * 风格偏好规则 —— 根据用户偏好过滤推荐
 *
 * 优先级 4
 */
@Component
public class StylePreferenceRule implements Rule {

    @Override
    public String name() {
        return "风格偏好规则";
    }

    @Override
    public int priority() {
        return 4;
    }

    @Override
    public void evaluate(RuleContext context, RuleResult result) {
        if (context.getPreference() == null) return;

        var pref = context.getPreference();

        if (StrUtil.isNotBlank(pref.getStylePreferences())) {
            result.addReason("根据你的风格偏好「" + pref.getStylePreferences() + "」进行推荐");
        }

        // 如果有不喜欢的颜色，排除对应衣物
        if (StrUtil.isNotBlank(pref.getColorAvoid())) {
            String[] avoidColors = pref.getColorAvoid().split(",");
            // 衣物过滤将在引擎层进行
            result.addReason("已排除你不喜欢的颜色类别");
        }

        // 如果用户关注时尚趋势
        if (Integer.valueOf(1).equals(pref.getFollowTrend())) {
            result.addReason("为你融入本季流行元素");
        }
    }
}
