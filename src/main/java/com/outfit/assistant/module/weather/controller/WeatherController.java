package com.outfit.assistant.module.weather.controller;

import com.outfit.assistant.common.result.Result;
import com.outfit.assistant.module.weather.dto.WeatherVO;
import com.outfit.assistant.module.weather.service.WeatherService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "天气服务")
@RestController
@RequestMapping("/weather")
@RequiredArgsConstructor
public class WeatherController {

    private final WeatherService weatherService;

    @Operation(summary = "根据城市ID获取天气")
    @GetMapping("/{cityId}")
    public Result<WeatherVO> getWeatherByCityId(@PathVariable String cityId) {
        WeatherVO weather = weatherService.getWeatherByCityId(cityId);
        return weather != null ? Result.success(weather) : Result.error("天气查询失败");
    }
}
