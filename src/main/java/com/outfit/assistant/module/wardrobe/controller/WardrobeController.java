package com.outfit.assistant.module.wardrobe.controller;

import com.outfit.assistant.common.result.Result;
import com.outfit.assistant.module.wardrobe.dto.request.ClothingUpdateRequest;
import com.outfit.assistant.module.wardrobe.dto.request.ClothingUploadRequest;
import com.outfit.assistant.module.wardrobe.dto.response.ClothingItemVO;
import com.outfit.assistant.module.wardrobe.service.WardrobeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "虚拟衣柜")
@RestController
@RequestMapping("/wardrobe")
@RequiredArgsConstructor
public class WardrobeController {

    private final WardrobeService wardrobeService;

    @Operation(summary = "添加衣物")
    @PostMapping("/{userId}")
    public Result<ClothingItemVO> addClothing(
            @PathVariable Long userId,
            @Valid @RequestBody ClothingUploadRequest request) {
        return Result.success(wardrobeService.addClothing(userId, request));
    }

    @Operation(summary = "获取衣柜列表")
    @GetMapping("/{userId}")
    public Result<List<ClothingItemVO>> getUserWardrobe(
            @PathVariable Long userId,
            @RequestParam(required = false) Integer categoryId,
            @RequestParam(required = false) Integer season) {
        return Result.success(wardrobeService.getUserWardrobe(userId, categoryId, season));
    }

    @Operation(summary = "获取衣物详情")
    @GetMapping("/item/{clothingId}")
    public Result<ClothingItemVO> getClothingDetail(@PathVariable Long clothingId) {
        return Result.success(wardrobeService.getClothingDetail(clothingId));
    }

    @Operation(summary = "更新衣物信息")
    @PutMapping("/item/{clothingId}")
    public Result<ClothingItemVO> updateClothing(
            @PathVariable Long clothingId,
            @Valid @RequestBody ClothingUpdateRequest request) {
        return Result.success(wardrobeService.updateClothing(clothingId, request));
    }

    @Operation(summary = "删除衣物")
    @DeleteMapping("/item/{clothingId}")
    public Result<Void> deleteClothing(@PathVariable Long clothingId) {
        wardrobeService.deleteClothing(clothingId);
        return Result.success();
    }

    @Operation(summary = "穿着次数+1")
    @PostMapping("/item/{clothingId}/wear")
    public Result<Void> incrementWearCount(@PathVariable Long clothingId) {
        wardrobeService.incrementWearCount(clothingId);
        return Result.success();
    }

    @Operation(summary = "按分类获取衣柜")
    @GetMapping("/{userId}/by-category")
    public Result<List<ClothingItemVO>> getWardrobeByCategory(@PathVariable Long userId) {
        return Result.success(wardrobeService.getWardrobeByCategory(userId));
    }
}
