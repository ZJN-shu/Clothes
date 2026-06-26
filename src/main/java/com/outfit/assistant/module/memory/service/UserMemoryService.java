package com.outfit.assistant.module.memory.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public interface UserMemoryService {

    /**
     * 记录用户行为 → 更新偏好画像
     */
    void recordBehavior(Long userId, String behaviorType, String targetType,
                        Long targetId, List<String> tags);

    /**
     * 获取用户当前偏好标签（按得分降序，已衰减）
     */
    List<PreferenceEntry> getCurrentPreferences(Long userId);

    /**
     * 获取用户偏好历程（含时间线和峰值，不过期）
     */
    List<PreferenceTimeline> getPreferenceTimeline(Long userId);

    /**
     * 手动触发衰减计算
     */
    void applyDecay(Long userId);

    /**
     * 通用的衰减计算
     */
    void applyDecayForAll();

    class PreferenceEntry {
        public String tag;
        public BigDecimal score;
        public BigDecimal peakScore;
        public PreferenceEntry(String tag, BigDecimal score, BigDecimal peakScore) {
            this.tag = tag; this.score = score; this.peakScore = peakScore;
        }
    }

    class PreferenceTimeline {
        public String tag;
        public BigDecimal peakScore;
        public String firstSeenMonth;
        public String lastActiveMonth;
        public boolean isActive; // 是否仍在活跃
        public PreferenceTimeline(String tag, BigDecimal peakScore, String first, String last, boolean active) {
            this.tag = tag; this.peakScore = peakScore;
            this.firstSeenMonth = first; this.lastActiveMonth = last; this.isActive = active;
        }
    }
}
