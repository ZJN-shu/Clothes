package com.outfit.assistant.module.recommendation.engine.rule;

import lombok.Getter;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 规则执行结果
 */
@Getter
public class RuleResult {

    /** 必须排除的衣物ID */
    private final Set<Long> excludeItemIds = new HashSet<>();

    /** 必须包含的分类ID */
    private final Set<Integer> requireCategoryIds = new HashSet<>();

    /** 推荐理由片段 */
    private final List<String> reasonFragments = new ArrayList<>();

    /** 温度范围约束 [min, max] */
    private Integer tempMin;
    private Integer tempMax;

    /** 是否短路（跳过后续规则） */
    private boolean shortCircuited;

    /** 强制性结论（非空时直接使用） */
    private String forcedConclusion;

    public static RuleResult create() {
        return new RuleResult();
    }

    public void excludeItem(Long itemId) {
        excludeItemIds.add(itemId);
    }

    public void requireCategory(Integer categoryId) {
        requireCategoryIds.add(categoryId);
    }

    public void addReason(String reason) {
        reasonFragments.add(reason);
    }

    public void shortCircuit() {
        this.shortCircuited = true;
    }

    public void setForcedConclusion(String conclusion) {
        this.forcedConclusion = conclusion;
        this.shortCircuited = true;
    }

    public void setTempRange(Integer min, Integer max) {
        this.tempMin = min;
        this.tempMax = max;
    }
}
