package com.outfit.assistant.module.memory.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.outfit.assistant.module.memory.entity.UserBehavior;
import com.outfit.assistant.module.memory.entity.UserStyleMemory;
import com.outfit.assistant.module.memory.mapper.UserBehaviorMapper;
import com.outfit.assistant.module.memory.mapper.UserStyleMemoryMapper;
import com.outfit.assistant.module.memory.service.UserMemoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 用户记忆服务 —— 偏好学习与时间衰减
 *
 * 核心算法：
 * 1. 每种行为有基础权重（点赞=5，浏览=1...）
 * 2. 偏好得分随时间指数衰减：score(t) = score * 0.5^(天数/半衰期)
 * 3. 半衰期默认30天：30天前的行为权重只剩50%
 * 4. 超过半年的偏好从活跃推荐中排除，但保留在用户历程中
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserMemoryServiceImpl implements UserMemoryService {

    private static final int HALF_LIFE_DAYS = 30;
    private static final int ARCHIVE_DAYS = 180; // 半年归档

    private static final Map<String, BigDecimal> BEHAVIOR_WEIGHTS = Map.of(
            "browse",      BigDecimal.valueOf(1),
            "like",        BigDecimal.valueOf(5),
            "comment",     BigDecimal.valueOf(3),
            "favorite",    BigDecimal.valueOf(4),
            "create_post", BigDecimal.valueOf(3)
    );

    private final UserBehaviorMapper behaviorMapper;
    private final UserStyleMemoryMapper preferenceMapper;

    @Override
    @Transactional
    public void recordBehavior(Long userId, String behaviorType, String targetType,
                                Long targetId, List<String> tags) {
        if (tags == null || tags.isEmpty()) return;

        BigDecimal weight = BEHAVIOR_WEIGHTS.getOrDefault(behaviorType, BigDecimal.ONE);

        // 1. 记录原始行为日志
        UserBehavior log = new UserBehavior();
        log.setUserId(userId);
        log.setBehaviorType(behaviorType);
        log.setTargetType(targetType);
        log.setTargetId(targetId);
        log.setTags(String.join(",", tags));
        log.setWeight(weight);
        behaviorMapper.insert(log);

        // 2. 更新偏好画像
        for (String tag : tags) {
            if (StrUtil.isBlank(tag)) continue;
            updatePreference(userId, tag.trim(), weight);
        }
    }

    private void updatePreference(Long userId, String tag, BigDecimal weight) {
        UserStyleMemory pref = preferenceMapper.selectOne(
                new LambdaQueryWrapper<UserStyleMemory>()
                        .eq(UserStyleMemory::getUserId, userId)
                        .eq(UserStyleMemory::getTag, tag));
        LocalDateTime now = LocalDateTime.now();

        if (pref == null) {
            pref = new UserStyleMemory();
            pref.setUserId(userId);
            pref.setTag(tag);
            pref.setScore(weight);
            pref.setPeakScore(weight);
            pref.setFirstSeenAt(now);
            pref.setLastActiveAt(now);
            preferenceMapper.insert(pref);
        } else {
            // 先衰减旧分数
            BigDecimal decayedScore = decayScore(pref.getScore(), pref.getLastActiveAt(), now);
            BigDecimal newScore = decayedScore.add(weight);
            pref.setScore(newScore);
            if (newScore.compareTo(pref.getPeakScore()) > 0) {
                pref.setPeakScore(newScore);
            }
            pref.setLastActiveAt(now);
            preferenceMapper.updateById(pref);
        }
    }

    @Override
    public List<PreferenceEntry> getCurrentPreferences(Long userId) {
        List<UserStyleMemory> prefs = preferenceMapper.selectList(
                new LambdaQueryWrapper<UserStyleMemory>()
                        .eq(UserStyleMemory::getUserId, userId));

        LocalDateTime now = LocalDateTime.now();
        List<PreferenceEntry> result = new ArrayList<>();

        for (UserStyleMemory p : prefs) {
            BigDecimal currentScore = decayScore(p.getScore(), p.getLastActiveAt(), now);
            // 只返回活跃偏好（半年内）
            long daysSinceActive = ChronoUnit.DAYS.between(p.getLastActiveAt(), now);
            if (daysSinceActive <= ARCHIVE_DAYS && currentScore.compareTo(BigDecimal.valueOf(0.5)) > 0) {
                result.add(new PreferenceEntry(p.getTag(), currentScore, p.getPeakScore()));
            }
        }

        result.sort((a, b) -> b.score.compareTo(a.score));
        return result;
    }

    @Override
    public List<PreferenceTimeline> getPreferenceTimeline(Long userId) {
        List<UserStyleMemory> prefs = preferenceMapper.selectList(
                new LambdaQueryWrapper<UserStyleMemory>()
                        .eq(UserStyleMemory::getUserId, userId)
                        .orderByDesc(UserStyleMemory::getPeakScore));

        LocalDateTime now = LocalDateTime.now();
        return prefs.stream().map(p -> {
            long daysSinceActive = ChronoUnit.DAYS.between(p.getLastActiveAt(), now);
            return new PreferenceTimeline(
                    p.getTag(),
                    p.getPeakScore(),
                    p.getFirstSeenAt().getYear() + "年" + p.getFirstSeenAt().getMonthValue() + "月",
                    p.getLastActiveAt().getYear() + "年" + p.getLastActiveAt().getMonthValue() + "月",
                    daysSinceActive <= ARCHIVE_DAYS
            );
        }).toList();
    }

    @Override
    @Transactional
    public void applyDecay(Long userId) {
        List<UserStyleMemory> prefs = preferenceMapper.selectList(
                new LambdaQueryWrapper<UserStyleMemory>()
                        .eq(UserStyleMemory::getUserId, userId));
        LocalDateTime now = LocalDateTime.now();
        for (UserStyleMemory p : prefs) {
            p.setScore(decayScore(p.getScore(), p.getLastActiveAt(), now));
            preferenceMapper.updateById(p);
        }
    }

    @Override
    @Transactional
    public void applyDecayForAll() {
        List<UserStyleMemory> all = preferenceMapper.selectList(null);
        LocalDateTime now = LocalDateTime.now();
        for (UserStyleMemory p : all) {
            p.setScore(decayScore(p.getScore(), p.getLastActiveAt(), now));
            preferenceMapper.updateById(p);
        }
        log.info("全局偏好衰减完成，共处理 {} 条", all.size());
    }

    /**
     * 时间衰减算法
     * score(t) = score * 0.5 ^ (days / halfLife)
     */
    private BigDecimal decayScore(BigDecimal score, LocalDateTime lastActive, LocalDateTime now) {
        if (score == null || score.compareTo(BigDecimal.ZERO) <= 0) return BigDecimal.ZERO;
        long days = ChronoUnit.DAYS.between(lastActive, now);
        if (days <= 0) return score;

        // 计算衰减因子 = 0.5 ^ (days / halfLife)
        double factor = Math.pow(0.5, (double) days / HALF_LIFE_DAYS);
        return score.multiply(BigDecimal.valueOf(factor))
                .setScale(4, RoundingMode.HALF_UP);
    }
}
