package com.outfit.assistant.module.user.service;

import com.outfit.assistant.module.user.dto.request.UserProfileUpdateRequest;
import com.outfit.assistant.module.user.dto.request.WechatLoginRequest;
import com.outfit.assistant.module.user.dto.response.LoginVO;
import com.outfit.assistant.module.user.dto.response.UserVO;

public interface UserService {

    /**
     * 微信登录 / 自动注册
     */
    LoginVO wechatLogin(WechatLoginRequest request);

    /**
     * 获取用户信息
     */
    UserVO getUserInfo(Long userId);

    /**
     * 更新用户信息
     */
    UserVO updateProfile(Long userId, UserProfileUpdateRequest request);

    /**
     * 通过openId查找用户
     */
    Long getUserIdByToken(String token);
}
