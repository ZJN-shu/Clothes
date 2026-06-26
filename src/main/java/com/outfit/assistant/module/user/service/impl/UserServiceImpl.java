package com.outfit.assistant.module.user.service.impl;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.outfit.assistant.common.constant.ApiConstants;
import com.outfit.assistant.common.exception.BusinessException;
import com.outfit.assistant.common.exception.ErrorCode;
import com.outfit.assistant.module.user.dto.request.UserProfileUpdateRequest;
import com.outfit.assistant.module.user.dto.request.WechatLoginRequest;
import com.outfit.assistant.module.user.dto.response.LoginVO;
import com.outfit.assistant.module.user.dto.response.UserVO;
import com.outfit.assistant.module.user.entity.User;
import com.outfit.assistant.module.user.mapper.UserMapper;
import com.outfit.assistant.module.user.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final org.springframework.data.redis.core.StringRedisTemplate stringRedisTemplate;

    @Override
    @Transactional
    public LoginVO wechatLogin(WechatLoginRequest request) {
        // 实际项目中：调用微信接口 code -> openId
        // 此处模拟微信登录流程
        String openId = simulateWechatCode2Session(request.getCode());

        // 查找或创建用户
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getOpenId, openId));
        boolean isNewUser = false;

        if (user == null) {
            user = new User();
            user.setOpenId(openId);
            user.setNickname(StrUtil.isNotBlank(request.getNickname())
                    ? request.getNickname() : "微信用户");
            user.setAvatarUrl(request.getAvatarUrl());
            user.setGender(request.getGender() != null ? request.getGender() : 0);
            user.setStatus(0);
            user.setLastLoginTime(LocalDateTime.now());
            userMapper.insert(user);
            isNewUser = true;
        } else {
            user.setLastLoginTime(LocalDateTime.now());
            if (StrUtil.isNotBlank(request.getNickname())) {
                user.setNickname(request.getNickname());
            }
            if (StrUtil.isNotBlank(request.getAvatarUrl())) {
                user.setAvatarUrl(request.getAvatarUrl());
            }
            userMapper.updateById(user);
        }

        // 生成token，Redis不可用时降级
        String token = IdUtil.fastSimpleUUID();
        try {
            stringRedisTemplate.opsForValue().set(
                    ApiConstants.RedisKey.tokenKey(token),
                    String.valueOf(user.getId()),
                    7, TimeUnit.DAYS);
        } catch (Exception e) {
            log.warn("Redis不可用，跳过token缓存: {}", e.getMessage());
        }

        return LoginVO.builder()
                .userId(user.getId())
                .token(token)
                .expireIn(7 * 24 * 3600L)
                .isNewUser(isNewUser)
                .build();
    }

    @Override
    public UserVO getUserInfo(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ErrorCode.USER_NOT_EXIST);
        }
        return toUserVO(user);
    }

    @Override
    @Transactional
    public UserVO updateProfile(Long userId, UserProfileUpdateRequest request) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ErrorCode.USER_NOT_EXIST);
        }

        if (StrUtil.isNotBlank(request.getNickname())) {
            user.setNickname(request.getNickname());
        }
        if (StrUtil.isNotBlank(request.getAvatarUrl())) {
            user.setAvatarUrl(request.getAvatarUrl());
        }
        if (StrUtil.isNotBlank(request.getPhone())) {
            user.setPhone(request.getPhone());
        }
        if (request.getGender() != null) {
            user.setGender(request.getGender());
        }
        if (StrUtil.isNotBlank(request.getCity())) {
            user.setCity(request.getCity());
        }

        userMapper.updateById(user);
        return toUserVO(user);
    }

    @Override
    public Long getUserIdByToken(String token) {
        String userIdStr = stringRedisTemplate.opsForValue()
                .get(ApiConstants.RedisKey.tokenKey(token));
        if (userIdStr == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED);
        }
        return Long.valueOf(userIdStr);
    }

    private UserVO toUserVO(User user) {
        return UserVO.builder()
                .id(user.getId())
                .nickname(user.getNickname())
                .avatarUrl(user.getAvatarUrl())
                .gender(user.getGender())
                .city(user.getCity())
                .phone(user.getPhone())
                .createdAt(user.getCreatedAt())
                .build();
    }

    /**
     * 模拟微信 code2Session 接口
     * 生产环境需替换为真实HTTP调用
     */
    private String simulateWechatCode2Session(String code) {
        // 模拟：用code作为openId的一部分，实际应调用微信API
        return "mock_openid_" + code.hashCode();
    }
}
