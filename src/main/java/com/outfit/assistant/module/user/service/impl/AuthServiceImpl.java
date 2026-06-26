package com.outfit.assistant.module.user.service.impl;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.outfit.assistant.common.constant.ApiConstants;
import com.outfit.assistant.common.exception.BusinessException;
import com.outfit.assistant.common.exception.ErrorCode;
import com.outfit.assistant.module.user.dto.request.LoginRequest;
import com.outfit.assistant.module.user.dto.request.RegisterRequest;
import com.outfit.assistant.module.user.dto.response.LoginVO;
import com.outfit.assistant.module.user.entity.User;
import com.outfit.assistant.module.user.mapper.UserMapper;
import com.outfit.assistant.module.user.service.AuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final StringRedisTemplate stringRedisTemplate;

    @Override
    @Transactional
    public LoginVO register(RegisterRequest request) {
        String username = request.getUsername().trim().toLowerCase();

        // 检查用户名是否已存在
        User exist = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, username));
        if (exist != null) {
            throw new BusinessException(400, "用户名已存在");
        }

        // 创建用户
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setLoginType("web");
        user.setNickname(StrUtil.isNotBlank(request.getNickname())
                ? request.getNickname() : username);
        user.setStatus(0);
        user.setLastLoginTime(LocalDateTime.now());
        userMapper.insert(user);

        // 生成token
        String token = generateAndCacheToken(user.getId());

        log.info("新用户注册: id={}, username={}", user.getId(), username);

        return LoginVO.builder()
                .userId(user.getId())
                .token(token)
                .expireIn(7 * 24 * 3600L)
                .isNewUser(true)
                .build();
    }

    @Override
    @Transactional
    public LoginVO login(LoginRequest request) {
        String username = request.getUsername().trim().toLowerCase();

        // 查找用户
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, username));
        if (user == null) {
            throw new BusinessException(400, "用户名或密码错误");
        }

        // 校验密码
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BusinessException(400, "用户名或密码错误");
        }

        // 更新登录时间
        user.setLastLoginTime(LocalDateTime.now());
        userMapper.updateById(user);

        // 生成token
        String token = generateAndCacheToken(user.getId());

        log.info("用户登录: id={}, username={}", user.getId(), username);

        return LoginVO.builder()
                .userId(user.getId())
                .token(token)
                .expireIn(7 * 24 * 3600L)
                .isNewUser(false)
                .build();
    }

    @Override
    public LoginVO verifyToken(String token) {
        if (StrUtil.isBlank(token)) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED);
        }
        try {
            String userIdStr = stringRedisTemplate.opsForValue()
                    .get(ApiConstants.RedisKey.tokenKey(token));
            if (userIdStr == null) {
                throw new BusinessException(ErrorCode.UNAUTHORIZED, "登录已过期，请重新登录");
            }
            // 刷新token有效期
            stringRedisTemplate.expire(ApiConstants.RedisKey.tokenKey(token),
                    7, TimeUnit.DAYS);

            Long userId = Long.valueOf(userIdStr);
            User user = userMapper.selectById(userId);
            if (user == null) {
                throw new BusinessException(ErrorCode.UNAUTHORIZED);
            }

            return LoginVO.builder()
                    .userId(userId)
                    .token(token)
                    .expireIn(7 * 24 * 3600L)
                    .isNewUser(false)
                    .build();
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.warn("Redis不可用，跳过token验证: {}", e.getMessage());
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "登录验证失败");
        }
    }

    private String generateAndCacheToken(Long userId) {
        String token = IdUtil.fastSimpleUUID();
        try {
            stringRedisTemplate.opsForValue().set(
                    ApiConstants.RedisKey.tokenKey(token),
                    String.valueOf(userId),
                    7, TimeUnit.DAYS);
        } catch (Exception e) {
            log.warn("Redis不可用，跳过token缓存: {}", e.getMessage());
        }
        return token;
    }
}
