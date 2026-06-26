package com.outfit.assistant.module.user.service;

import com.outfit.assistant.module.user.dto.request.LoginRequest;
import com.outfit.assistant.module.user.dto.request.RegisterRequest;
import com.outfit.assistant.module.user.dto.response.LoginVO;

public interface AuthService {

    /**
     * 注册
     */
    LoginVO register(RegisterRequest request);

    /**
     * 登录
     */
    LoginVO login(LoginRequest request);

    /**
     * 验证 token 有效性，返回用户信息
     */
    LoginVO verifyToken(String token);
}
