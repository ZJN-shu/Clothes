package com.outfit.assistant.module.body.service;

import com.outfit.assistant.module.body.dto.request.BodyProfileRequest;
import com.outfit.assistant.module.body.dto.request.PreferenceRequest;
import com.outfit.assistant.module.body.dto.response.BodyProfileVO;
import com.outfit.assistant.module.body.dto.response.PreferenceVO;

import java.util.List;

public interface BodyProfileService {

    /**
     * 创建/更新体质信息
     */
    BodyProfileVO saveBodyProfile(Long userId, BodyProfileRequest request);

    /**
     * 获取最新体质信息
     */
    BodyProfileVO getLatestProfile(Long userId);

    /**
     * 获取体质历史记录
     */
    List<BodyProfileVO> getProfileHistory(Long userId);

    /**
     * 创建/更新偏好设置
     */
    PreferenceVO savePreference(Long userId, PreferenceRequest request);

    /**
     * 获取偏好设置
     */
    PreferenceVO getPreference(Long userId);
}
