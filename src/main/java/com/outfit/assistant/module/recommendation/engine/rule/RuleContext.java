package com.outfit.assistant.module.recommendation.engine.rule;

import com.outfit.assistant.module.body.entity.BodyProfile;
import com.outfit.assistant.module.body.entity.UserPreference;
import com.outfit.assistant.module.wardrobe.entity.ClothingItem;
import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * 规则引擎上下文 —— 承载所有输入数据
 */
@Data
@Builder
public class RuleContext {

    /** 用户ID */
    private Long userId;

    /** 场合 */
    private String occasion;

    /** 心情/风格倾向 */
    private String mood;

    /** 当前温度(℃) */
    private Integer temperature;

    /** 天气描述 */
    private String weatherCondition;

    /** 衣柜中的衣物列表 */
    private List<ClothingItem> wardrobeItems;

    /** 用户体质信息 */
    private BodyProfile bodyProfile;

    /** 用户偏好 */
    private UserPreference preference;

    /** 是否是雨天 */
    public boolean isRainy() {
        return weatherCondition != null && (
                weatherCondition.contains("雨") ||
                weatherCondition.contains("rain") ||
                weatherCondition.contains("雪"));
    }

    /** 是否是寒冷天气 */
    public boolean isCold() {
        return temperature != null && temperature <= 10;
    }

    /** 是否是炎热天气 */
    public boolean isHot() {
        return temperature != null && temperature >= 28;
    }

    /** 是否温和天气 */
    public boolean isMild() {
        return temperature != null && temperature > 10 && temperature < 28;
    }
}
