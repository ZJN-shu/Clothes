package com.outfit.assistant.module.wardrobe.service;

import com.outfit.assistant.module.wardrobe.dto.request.ClothingUploadRequest;
import com.outfit.assistant.module.wardrobe.dto.request.ClothingUpdateRequest;
import com.outfit.assistant.module.wardrobe.dto.response.ClothingItemVO;

import java.util.List;

public interface WardrobeService {

    /**
     * 添加衣物
     */
    ClothingItemVO addClothing(Long userId, ClothingUploadRequest request);

    /**
     * 获取用户的衣柜列表
     */
    List<ClothingItemVO> getUserWardrobe(Long userId, Integer categoryId, Integer season);

    /**
     * 获取衣物详情
     */
    ClothingItemVO getClothingDetail(Long clothingId);

    /**
     * 更新衣物信息
     */
    ClothingItemVO updateClothing(Long clothingId, ClothingUpdateRequest request);

    /**
     * 删除衣物（逻辑删除）
     */
    void deleteClothing(Long clothingId);

    /**
     * 记录穿着次数+1
     */
    void incrementWearCount(Long clothingId);

    /**
     * 获取衣柜的衣物分类列表
     */
    List<ClothingItemVO> getWardrobeByCategory(Long userId);
}
