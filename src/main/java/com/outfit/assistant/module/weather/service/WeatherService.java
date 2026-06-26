package com.outfit.assistant.module.weather.service;

import com.outfit.assistant.module.weather.dto.WeatherVO;

public interface WeatherService {

    /**
     * 根据城市ID获取天气（含缓存）
     */
    WeatherVO getWeatherByCityId(String cityId);

    /**
     * 根据城市名获取天气
     */
    WeatherVO getWeatherByCityName(String cityName);
}
