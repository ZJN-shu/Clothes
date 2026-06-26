package com.outfit.assistant.module.weather.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

/**
 * 和风天气API响应DTO
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class WeatherResponse {

    private String code;
    private String updateTime;
    private String fxLink;
    private Now now;
    private Refer refer;

    @JsonIgnoreProperties(ignoreUnknown = true)
    @Data
    public static class Now {
        private String obsTime;
        private String temp;
        private String feelsLike;
        private String icon;
        private String text;
        private String windDir;
        private String windScale;
        private String windSpeed;
        private String humidity;
        private String precip;
        private String pressure;
        private String vis;
        private String cloud;
        private String dew;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    @Data
    public static class Refer {
        private java.util.List<String> sources;
        private java.util.List<String> license;
    }
}
