package com.outfit.assistant.agent.core;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.outfit.assistant.module.body.entity.BodyProfile;
import com.outfit.assistant.module.body.entity.UserPreference;
import com.outfit.assistant.module.body.mapper.BodyProfileMapper;
import com.outfit.assistant.module.body.mapper.UserPreferenceMapper;
import com.outfit.assistant.module.user.entity.User;
import com.outfit.assistant.module.user.mapper.UserMapper;
import com.outfit.assistant.module.wardrobe.entity.ClothingItem;
import com.outfit.assistant.module.wardrobe.mapper.ClothingItemMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Agent 上下文构建器
 *
 * 收集所有与用户相关的数据，构建完整的上下文供Agent推理使用。
 */
@Component
@RequiredArgsConstructor
public class ContextBuilder {

    private final UserMapper userMapper;
    private final ClothingItemMapper clothingItemMapper;
    private final BodyProfileMapper bodyProfileMapper;
    private final UserPreferenceMapper preferenceMapper;

    /**
     * 构建Agent上下文
     */
    public AgentContext build(Long userId) {
        User user = userMapper.selectById(userId);
        List<ClothingItem> wardrobe = clothingItemMapper.selectList(
                new LambdaQueryWrapper<ClothingItem>()
                        .eq(ClothingItem::getUserId, userId)
                        .eq(ClothingItem::getStatus, 0));
        BodyProfile bodyProfile = bodyProfileMapper.selectOne(
                new LambdaQueryWrapper<BodyProfile>()
                        .eq(BodyProfile::getUserId, userId)
                        .orderByDesc(BodyProfile::getMeasureDate)
                        .last("LIMIT 1"));
        UserPreference preference = preferenceMapper.selectOne(
                new LambdaQueryWrapper<UserPreference>()
                        .eq(UserPreference::getUserId, userId));

        return AgentContext.builder()
                .user(user)
                .wardrobe(wardrobe)
                .wardrobeCount(wardrobe.size())
                .bodyProfile(bodyProfile)
                .preference(preference)
                .build();
    }

    @lombok.Builder
    @lombok.Data
    public static class AgentContext {
        private User user;
        private List<ClothingItem> wardrobe;
        private int wardrobeCount;
        private BodyProfile bodyProfile;
        private UserPreference preference;

        /** 生成简洁的文本摘要供LLM使用 */
        public String toSummary() {
            StringBuilder sb = new StringBuilder();
            sb.append("用户信息：").append(user != null ? user.getNickname() : "未知").append("\n");
            if (bodyProfile != null) {
                sb.append(String.format("体型：%s，身高：%scm，体重：%skg\n",
                        bodyProfile.getBodyShape(),
                        bodyProfile.getHeight(),
                        bodyProfile.getWeight()));
            }
            if (preference != null) {
                sb.append(String.format("风格偏好：%s\n", preference.getStylePreferences()));
                sb.append(String.format("颜色偏好：%s\n", preference.getColorPreferences()));
                sb.append(String.format("常去场合：%s\n", preference.getFrequentOccasions()));
            }
            sb.append(String.format("衣柜共有 %d 件衣物", wardrobeCount));
            return sb.toString();
        }
    }
}
