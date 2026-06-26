package com.outfit.assistant.module.recommendation.engine.rule;

/**
 * 规则接口 —— 所有推荐规则实现此接口
 *
 * 替代Drools的DRL文件，每个规则是一个Spring Bean，
 * 自动被 RuleEngine 收集并排序执行。
 */
public interface Rule {

    /**
     * 规则名称
     */
    String name();

    /**
     * 优先级（数值越小越先执行）
     */
    int priority();

    /**
     * 执行规则逻辑
     *
     * @param context 规则上下文（包含输入条件）
     * @param result  规则结果（可追加约束、结论，或短路）
     */
    void evaluate(RuleContext context, RuleResult result);
}
