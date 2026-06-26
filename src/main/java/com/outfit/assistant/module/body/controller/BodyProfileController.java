package com.outfit.assistant.module.body.controller;

import com.outfit.assistant.common.result.Result;
import com.outfit.assistant.module.body.dto.request.BodyProfileRequest;
import com.outfit.assistant.module.body.dto.request.PreferenceRequest;
import com.outfit.assistant.module.body.dto.response.BodyProfileVO;
import com.outfit.assistant.module.body.dto.response.PreferenceVO;
import com.outfit.assistant.module.body.service.BodyProfileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "体质与偏好管理")
@RestController
@RequestMapping("/body")
@RequiredArgsConstructor
public class BodyProfileController {

    private final BodyProfileService bodyProfileService;

    @Operation(summary = "保存体质信息")
    @PostMapping("/profile/{userId}")
    public Result<BodyProfileVO> saveProfile(
            @PathVariable Long userId,
            @Valid @RequestBody BodyProfileRequest request) {
        return Result.success(bodyProfileService.saveBodyProfile(userId, request));
    }

    @Operation(summary = "获取最新体质信息")
    @GetMapping("/profile/{userId}/latest")
    public Result<BodyProfileVO> getLatestProfile(@PathVariable Long userId) {
        return Result.success(bodyProfileService.getLatestProfile(userId));
    }

    @Operation(summary = "获取体质历史记录")
    @GetMapping("/profile/{userId}/history")
    public Result<List<BodyProfileVO>> getProfileHistory(@PathVariable Long userId) {
        return Result.success(bodyProfileService.getProfileHistory(userId));
    }

    @Operation(summary = "保存风格偏好")
    @PostMapping("/preference/{userId}")
    public Result<PreferenceVO> savePreference(
            @PathVariable Long userId,
            @Valid @RequestBody PreferenceRequest request) {
        return Result.success(bodyProfileService.savePreference(userId, request));
    }

    @Operation(summary = "获取风格偏好")
    @GetMapping("/preference/{userId}")
    public Result<PreferenceVO> getPreference(@PathVariable Long userId) {
        return Result.success(bodyProfileService.getPreference(userId));
    }
}
