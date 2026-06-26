package com.outfit.assistant.module.weather.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "天气信息VO")
public class WeatherVO {

    @Schema(description = "城市名")
    private String cityName;

    @Schema(description = "当前温度(℃)")
    private Integer temp;

    @Schema(description = "体感温度(℃)")
    private Integer feelsLike;

    @Schema(description = "天气描述")
    private String conditionDesc;

    @Schema(description = "湿度")
    private Integer humidity;

    @Schema(description = "风力")
    private String windLevel;

    @Schema(description = "穿衣建议")
    private String dressingAdvice;

    @Schema(description = "最高温度")
    private Integer tempMax;

    @Schema(description = "最低温度")
    private Integer tempMin;
}
