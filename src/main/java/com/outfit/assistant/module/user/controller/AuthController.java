package com.outfit.assistant.module.user.controller;

import com.outfit.assistant.common.result.Result;
import com.outfit.assistant.module.user.dto.request.LoginRequest;
import com.outfit.assistant.module.user.dto.request.RegisterRequest;
import com.outfit.assistant.module.user.dto.response.LoginVO;
import com.outfit.assistant.module.user.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Tag(name = "账号登录")
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @Operation(summary = "注册")
    @PostMapping("/register")
    public Result<LoginVO> register(@Valid @RequestBody RegisterRequest request) {
        return Result.success(authService.register(request));
    }

    @Operation(summary = "登录")
    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginRequest request) {
        return Result.success(authService.login(request));
    }

    @Operation(summary = "验证token有效性（页面刷新时调用）")
    @GetMapping("/verify")
    public Result<LoginVO> verifyToken(@RequestParam String token) {
        return Result.success(authService.verifyToken(token));
    }
}
