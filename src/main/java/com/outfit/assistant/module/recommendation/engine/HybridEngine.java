package com.outfit.assistant.module.recommendation.engine;

import cn.hutool.core.util.StrUtil;
import com.outfit.assistant.module.recommendation.engine.rule.RuleContext;
import com.outfit.assistant.module.recommendation.engine.rule.RuleResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 混合推荐引擎
 *
 * 采用"规则兜底 + LLM出彩"的双引擎策略：
 * 1. RuleEngine 先执行硬性规则（温度、场合、体型），保证"不出错"
 * 2. LLM Agent 基于规则结果 + 用户上下文生成个性化建议，负责"出彩"
 * 3. 最终结果由 HybridEngine 综合评分输出
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class HybridEngine {

    private final RuleEngine ruleEngine;

    /**
     * 执行推荐流程
     *
     * @return 规则引擎执行结果 + 推荐上下文
     */
    public EngineResult recommend(RuleContext context) {
        // Step 1: 规则引擎兜底
        RuleResult ruleResult = ruleEngine.execute(context);

        // Step 2: 汇总规则结果
        String ruleSummary = buildRuleSummary(ruleResult);
        log.info("规则引擎推荐完成: {}", ruleSummary);

        // Step 3: 返回结果，LLM Agent后续使用
        return EngineResult.builder()
                .ruleResult(ruleResult)
                .ruleSummary(ruleSummary)
                .context(context)
                .build();
    }

    private String buildRuleSummary(RuleResult result) {
        if (result.getForcedConclusion() != null) {
            return "规则结论: " + result.getForcedConclusion();
        }
        return String.join("; ", result.getReasonFragments());
    }

    @lombok.Builder
    @lombok.Data
    public static class EngineResult {
        private RuleResult ruleResult;
        private String ruleSummary;
        private RuleContext context;

        public boolean hasForcedConclusion() {
            return ruleResult != null && ruleResult.getForcedConclusion() != null;
        }

        public String getForcedStyleTag() {
            return ruleResult != null ? ruleResult.getForcedConclusion() : null;
        }

        public String getReasons() {
            if (StrUtil.isBlank(ruleSummary)) {
                return "基于你的个人信息和当前天气条件";
            }
            return ruleSummary;
        }
    }
}
