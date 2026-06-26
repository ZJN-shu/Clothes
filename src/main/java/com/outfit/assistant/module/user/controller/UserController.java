package com.outfit.assistant.module.user.controller;

import com.outfit.assistant.common.result.Result;
import com.outfit.assistant.module.user.dto.request.UserProfileUpdateRequest;
import com.outfit.assistant.module.user.dto.request.WechatLoginRequest;
import com.outfit.assistant.module.user.dto.response.LoginVO;
import com.outfit.assistant.module.user.dto.response.UserVO;
import com.outfit.assistant.module.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "用户管理")
@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @Operation(summary = "微信登录")
    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody WechatLoginRequest request) {
        return Result.success(userService.wechatLogin(request));
    }

    @Operation(summary = "获取用户信息")
    @GetMapping("/{userId}")
    public Result<UserVO> getUserInfo(@PathVariable Long userId) {
        return Result.success(userService.getUserInfo(userId));
    }

    @Operation(summary = "更新用户信息")
    @PutMapping("/{userId}")
    public Result<UserVO> updateProfile(
            @PathVariable Long userId,
            @Valid @RequestBody UserProfileUpdateRequest request) {
        return Result.success(userService.updateProfile(userId, request));
    }
}
