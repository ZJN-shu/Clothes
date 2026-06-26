package com.outfit.assistant.module.wardrobe.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.outfit.assistant.common.exception.BusinessException;
import com.outfit.assistant.common.exception.ErrorCode;
import com.outfit.assistant.module.wardrobe.dto.request.ClothingUploadRequest;
import com.outfit.assistant.module.wardrobe.dto.request.ClothingUpdateRequest;
import com.outfit.assistant.module.wardrobe.dto.response.ClothingItemVO;
import com.outfit.assistant.module.wardrobe.entity.ClothingCategory;
import com.outfit.assistant.module.wardrobe.entity.ClothingItem;
import com.outfit.assistant.module.wardrobe.mapper.ClothingCategoryMapper;
import com.outfit.assistant.module.wardrobe.mapper.ClothingItemMapper;
import com.outfit.assistant.module.wardrobe.service.WardrobeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class WardrobeServiceImpl implements WardrobeService {

    private final ClothingItemMapper clothingItemMapper;
    private final ClothingCategoryMapper categoryMapper;

    @Override
    @Transactional
    public ClothingItemVO addClothing(Long userId, ClothingUploadRequest request) {
        // 验证分类
        if (categoryMapper.selectById(request.getCategoryId()) == null) {
            throw new BusinessException(ErrorCode.WARDROBE_CATEGORY_INVALID);
        }

        ClothingItem item = new ClothingItem();
        BeanUtil.copyProperties(request, item);
        item.setUserId(userId);
        item.setWearCount(0);
        item.setFavoriteLevel(3);
        item.setStatus(0);
        clothingItemMapper.insert(item);

        return toClothingItemVO(item);
    }

    @Override
    public List<ClothingItemVO> getUserWardrobe(Long userId, Integer categoryId, Integer season) {
        LambdaQueryWrapper<ClothingItem> wrapper = new LambdaQueryWrapper<ClothingItem>()
                .eq(ClothingItem::getUserId, userId)
                .eq(ClothingItem::getStatus, 0)
                .eq(categoryId != null, ClothingItem::getCategoryId, categoryId)
                .eq(season != null, ClothingItem::getSeason, season)
                .orderByDesc(ClothingItem::getCreatedAt);

        List<ClothingItem> items = clothingItemMapper.selectList(wrapper);
        return attachCategoryName(items);
    }

    @Override
    public ClothingItemVO getClothingDetail(Long clothingId) {
        ClothingItem item = clothingItemMapper.selectById(clothingId);
        if (item == null) {
            throw new BusinessException(ErrorCode.WARDROBE_ITEM_NOT_FOUND);
        }
        return toClothingItemVO(item);
    }

    @Override
    @Transactional
    public ClothingItemVO updateClothing(Long clothingId, ClothingUpdateRequest request) {
        ClothingItem item = clothingItemMapper.selectById(clothingId);
        if (item == null) {
            throw new BusinessException(ErrorCode.WARDROBE_ITEM_NOT_FOUND);
        }

        BeanUtil.copyProperties(request, item, CopyOptions.create().setIgnoreNullValue(true));
        clothingItemMapper.updateById(item);
        return toClothingItemVO(item);
    }

    @Override
    @Transactional
    public void deleteClothing(Long clothingId) {
        ClothingItem item = clothingItemMapper.selectById(clothingId);
        if (item == null) {
            throw new BusinessException(ErrorCode.WARDROBE_ITEM_NOT_FOUND);
        }
        clothingItemMapper.deleteById(clothingId);
    }

    @Override
    @Transactional
    public void incrementWearCount(Long clothingId) {
        ClothingItem item = clothingItemMapper.selectById(clothingId);
        if (item != null) {
            item.setWearCount(item.getWearCount() + 1);
            clothingItemMapper.updateById(item);
        }
    }

    @Override
    public List<ClothingItemVO> getWardrobeByCategory(Long userId) {
        List<ClothingItem> items = clothingItemMapper.selectList(
                new LambdaQueryWrapper<ClothingItem>()
                        .eq(ClothingItem::getUserId, userId)
                        .eq(ClothingItem::getStatus, 0)
                        .orderByDesc(ClothingItem::getCreatedAt));
        return attachCategoryName(items);
    }

    private ClothingItemVO toClothingItemVO(ClothingItem item) {
        ClothingItemVO vo = new ClothingItemVO();
        BeanUtil.copyProperties(item, vo);
        // 查询分类名
        ClothingCategory category = categoryMapper.selectById(item.getCategoryId());
        if (category != null) {
            vo.setCategoryName(category.getName());
        }
        return vo;
    }

    private List<ClothingItemVO> attachCategoryName(List<ClothingItem> items) {
        if (items.isEmpty()) return List.of();

        Map<Integer, String> categoryMap = categoryMapper.selectList(null).stream()
                .collect(Collectors.toMap(ClothingCategory::getId, ClothingCategory::getName));

        return items.stream().map(item -> {
            ClothingItemVO vo = new ClothingItemVO();
            BeanUtil.copyProperties(item, vo);
            vo.setCategoryName(categoryMap.get(item.getCategoryId()));
            return vo;
        }).toList();
    }
}
