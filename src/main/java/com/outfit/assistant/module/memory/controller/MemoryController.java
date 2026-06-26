package com.outfit.assistant.module.memory.controller;

import com.outfit.assistant.common.result.Result;
import com.outfit.assistant.module.memory.service.UserMemoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "用户记忆")
@RestController
@RequestMapping("/memory")
@RequiredArgsConstructor
public class MemoryController {

    private final UserMemoryService userMemoryService;

    @Operation(summary = "获取用户当前偏好标签（已衰减过滤）")
    @GetMapping("/preferences/{userId}")
    public Result<List<UserMemoryService.PreferenceEntry>> getPreferences(@PathVariable Long userId) {
        return Result.success(userMemoryService.getCurrentPreferences(userId));
    }

    @Operation(summary = "获取用户偏好历程（含时间线）")
    @GetMapping("/timeline/{userId}")
    public Result<List<UserMemoryService.PreferenceTimeline>> getTimeline(@PathVariable Long userId) {
        return Result.success(userMemoryService.getPreferenceTimeline(userId));
    }

    @Operation(summary = "手动触发衰减计算")
    @PostMapping("/decay/{userId}")
    public Result<Void> applyDecay(@PathVariable Long userId) {
        userMemoryService.applyDecay(userId);
        return Result.success();
    }
}
