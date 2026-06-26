package com.outfit.assistant.module.body.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.outfit.assistant.common.exception.BusinessException;
import com.outfit.assistant.common.exception.ErrorCode;
import com.outfit.assistant.module.body.dto.request.BodyProfileRequest;
import com.outfit.assistant.module.body.dto.request.PreferenceRequest;
import com.outfit.assistant.module.body.dto.response.BodyProfileVO;
import com.outfit.assistant.module.body.dto.response.PreferenceVO;
import com.outfit.assistant.module.body.entity.BodyProfile;
import com.outfit.assistant.module.body.entity.UserPreference;
import com.outfit.assistant.module.body.mapper.BodyProfileMapper;
import com.outfit.assistant.module.body.mapper.UserPreferenceMapper;
import com.outfit.assistant.module.body.service.BodyProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class BodyProfileServiceImpl implements BodyProfileService {

    private static final Map<String, String> BODY_SHAPE_LABELS = Map.of(
            "pear", "梨形身材",
            "apple", "苹果形身材",
            "hourglass", "沙漏形身材",
            "rectangle", "矩形身材",
            "inverted", "倒三角身材"
    );

    private final BodyProfileMapper bodyProfileMapper;
    private final UserPreferenceMapper preferenceMapper;

    @Override
    @Transactional
    public BodyProfileVO saveBodyProfile(Long userId, BodyProfileRequest request) {
        BodyProfile profile = new BodyProfile();
        BeanUtil.copyProperties(request, profile);
        profile.setUserId(userId);

        if (profile.getMeasureDate() == null) {
            profile.setMeasureDate(LocalDate.now());
        }

        bodyProfileMapper.insert(profile);
        return toBodyProfileVO(profile);
    }

    @Override
    public BodyProfileVO getLatestProfile(Long userId) {
        BodyProfile profile = bodyProfileMapper.selectOne(
                new LambdaQueryWrapper<BodyProfile>()
                        .eq(BodyProfile::getUserId, userId)
                        .orderByDesc(BodyProfile::getMeasureDate)
                        .last("LIMIT 1"));

        if (profile == null) {
            throw new BusinessException(ErrorCode.BODY_PROFILE_NOT_FOUND);
        }
        return toBodyProfileVO(profile);
    }

    @Override
    public List<BodyProfileVO> getProfileHistory(Long userId) {
        List<BodyProfile> profiles = bodyProfileMapper.selectList(
                new LambdaQueryWrapper<BodyProfile>()
                        .eq(BodyProfile::getUserId, userId)
                        .orderByDesc(BodyProfile::getMeasureDate));

        return profiles.stream().map(this::toBodyProfileVO).toList();
    }

    @Override
    @Transactional
    public PreferenceVO savePreference(Long userId, PreferenceRequest request) {
        UserPreference preference = preferenceMapper.selectOne(
                new LambdaQueryWrapper<UserPreference>()
                        .eq(UserPreference::getUserId, userId));

        if (preference == null) {
            preference = new UserPreference();
            preference.setUserId(userId);
            BeanUtil.copyProperties(request, preference);
            preferenceMapper.insert(preference);
        } else {
            BeanUtil.copyProperties(request, preference, CopyOptions.create().setIgnoreNullValue(true));
            preferenceMapper.updateById(preference);
        }

        return toPreferenceVO(preference);
    }

    @Override
    public PreferenceVO getPreference(Long userId) {
        UserPreference preference = preferenceMapper.selectOne(
                new LambdaQueryWrapper<UserPreference>()
                        .eq(UserPreference::getUserId, userId));

        if (preference == null) {
            throw new BusinessException(ErrorCode.PREFERENCE_NOT_FOUND);
        }
        return toPreferenceVO(preference);
    }

    private BodyProfileVO toBodyProfileVO(BodyProfile profile) {
        var builder = BodyProfileVO.builder()
                .id(profile.getId())
                .height(profile.getHeight())
                .weight(profile.getWeight())
                .shoulderWidth(profile.getShoulderWidth())
                .waistline(profile.getWaistline())
                .hipSize(profile.getHipSize())
                .bodyShape(profile.getBodyShape())
                .bodyShapeLabel(BODY_SHAPE_LABELS.getOrDefault(profile.getBodyShape(), "未知"))
                .measureDate(profile.getMeasureDate())
                .statusNote(profile.getStatusNote())
                .createdAt(profile.getCreatedAt());

        // 计算BMI
        if (profile.getHeight() != null && profile.getWeight() != null
                && profile.getHeight().compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal heightM = profile.getHeight().divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
            BigDecimal bmi = profile.getWeight().divide(
                    heightM.multiply(heightM), 1, RoundingMode.HALF_UP);
            builder.bmi(bmi);
        }

        return builder.build();
    }

    private PreferenceVO toPreferenceVO(UserPreference preference) {
        return PreferenceVO.builder()
                .id(preference.getId())
                .stylePreferences(preference.getStylePreferences())
                .styleAvoid(preference.getStyleAvoid())
                .colorPreferences(preference.getColorPreferences())
                .colorAvoid(preference.getColorAvoid())
                .frequentOccasions(preference.getFrequentOccasions())
                .followTrend(preference.getFollowTrend())
                .budgetRange(preference.getBudgetRange())
                .createdAt(preference.getCreatedAt())
                .build();
    }
}
