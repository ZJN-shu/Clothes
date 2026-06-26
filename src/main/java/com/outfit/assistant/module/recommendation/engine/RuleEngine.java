package com.outfit.assistant.module.recommendation.engine;

import com.outfit.assistant.module.recommendation.engine.rule.Rule;
import com.outfit.assistant.module.recommendation.engine.rule.RuleContext;
import com.outfit.assistant.module.recommendation.engine.rule.RuleResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;

/**
 * 轻量规则引擎 —— 替代Drools
 *
 * 采用策略链模式，每个规则实现 Rule 接口，按 priority 排序执行。
 * 相比Drools的优点：
 * 1. 无外部DSL依赖，纯Java可读性高
 * 2. 易于调试和单元测试
 * 3. 启动快，无编译开销
 * 4. 规则可以灵活组合
 */
@Slf4j
@Component
public class RuleEngine {

    private final List<Rule> rules;

    public RuleEngine(List<Rule> rules) {
        this.rules = rules.stream()
                .sorted(Comparator.comparingInt(Rule::priority))
                .toList();
        log.info("规则引擎初始化完成，加载 {} 条规则", this.rules.size());
        this.rules.forEach(rule -> log.info("  - [{}] {}", rule.priority(), rule.name()));
    }

    /**
     * 执行规则链
     * 按优先级顺序执行所有规则，每个规则可以：
     * - 给 context 添加约束/过滤条件
     * - 直接给出结论（短路后续规则）
     */
    public RuleResult execute(RuleContext context) {
        RuleResult result = RuleResult.create();

        for (Rule rule : rules) {
            if (result.isShortCircuited()) {
                log.debug("规则 {} 已短路，跳过后续规则", rule.name());
                break;
            }
            try {
                rule.evaluate(context, result);
                log.debug("规则 [{}] 执行完成", rule.name());
            } catch (Exception e) {
                log.error("规则 [{}] 执行异常: {}", rule.name(), e.getMessage());
            }
        }

        return result;
    }
}
