package com.outfit.assistant.module.weather.entity;

import lombok.Data;

import java.time.LocalDate;

/**
 * 天气信息（非数据库实体，用于缓存业务数据）
 */
@Data
public class WeatherInfo {

    /** 城市ID */
    private String cityId;

    /** 城市名 */
    private String cityName;

    /** 当前温度(℃) */
    private Integer temp;

    /** 体感温度(℃) */
    private Integer feelsLike;

    /** 天气状况: sunny/cloudy/rainy/snowy等 */
    private String condition;

    /** 天气中文描述 */
    private String conditionDesc;

    /** 湿度% */
    private Integer humidity;

    /** 风力等级 */
    private String windLevel;

    /** 穿衣建议(来自天气API) */
    private String dressingAdvice;

    /** 数据日期 */
    private LocalDate date;

    /** 最高温度 */
    private Integer tempMax;

    /** 最低温度 */
    private Integer tempMin;
}
