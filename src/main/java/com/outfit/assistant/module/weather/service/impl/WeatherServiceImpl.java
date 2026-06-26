package com.outfit.assistant.module.weather.service.impl;

import cn.hutool.core.util.StrUtil;
import com.outfit.assistant.common.constant.ApiConstants;
import com.outfit.assistant.module.weather.client.WeatherApiClient;
import com.outfit.assistant.module.weather.dto.WeatherVO;
import com.outfit.assistant.module.weather.service.WeatherService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class WeatherServiceImpl implements WeatherService {

    private final WeatherApiClient weatherApiClient;
    private final RedisTemplate<String, Object> redisTemplate;

    @Override
    public WeatherVO getWeatherByCityId(String cityId) {
        if (StrUtil.isBlank(cityId)) return null;

        // 尝试从缓存获取（缓存1小时）
        String cacheKey = ApiConstants.RedisKey.weatherKey(cityId);
        try {
            WeatherVO cached = (WeatherVO) redisTemplate.opsForValue().get(cacheKey);
            if (cached != null) {
                return cached;
            }
        } catch (Exception e) {
            log.warn("天气缓存读取失败，重新拉取: {}", e.getMessage());
            redisTemplate.delete(cacheKey);
        }

        // 调用API
        WeatherVO weather = weatherApiClient.getCurrentWeather(cityId);
        if (weather != null) {
            redisTemplate.opsForValue().set(cacheKey, weather, 1, TimeUnit.HOURS);
        }

        return weather;
    }

    @Override
    public WeatherVO getWeatherByCityName(String cityName) {
        // 简化：实际应用中需要城市名→城市ID的映射
        // 可以维护一张城市表或调用地理编码API
        log.warn("城市名查询天气暂未实现完整映射，使用cityName作为cityId: {}", cityName);
        return getWeatherByCityId(cityName);
    }
}
