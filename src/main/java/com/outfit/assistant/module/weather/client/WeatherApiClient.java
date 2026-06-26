package com.outfit.assistant.module.weather.client;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.outfit.assistant.module.weather.dto.WeatherVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * 天气API客户端（和风天气 v7）
 *
 * 使用 OkHttp 替代 RestTemplate，因为和风天气返回 gzip 压缩数据，
 * OkHttp 能自动处理解压缩。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class WeatherApiClient {

    @Value("${weather.api.key}")
    private String apiKey;

    @Value("${weather.api.base-url}")
    private String baseUrl;

    private final OkHttpClient okHttpClient = new OkHttpClient.Builder()
            .connectTimeout(5, TimeUnit.SECONDS)
            .readTimeout(5, TimeUnit.SECONDS)
            .build();

    /**
     * 查询实时天气
     */
    public WeatherVO getCurrentWeather(String cityId) {
        try {
            String url = String.format("%s/weather/now?location=%s&key=%s", baseUrl, cityId, apiKey);
            log.debug("请求天气API: {}", url);

            Request request = new Request.Builder()
                    .url(url)
                    .header("Accept", "application/json")
                    .build();

            try (Response response = okHttpClient.newCall(request).execute()) {
                if (!response.isSuccessful()) {
                    log.warn("天气API HTTP错误: {} {}", response.code(), response.message());
                    return null;
                }

                String body = response.body() != null ? response.body().string() : null;
                if (body == null || body.isBlank()) {
                    log.warn("天气API返回空响应");
                    return null;
                }

                JSONObject json = JSON.parseObject(body);
                String code = json.getString("code");
                if (!"200".equals(code)) {
                    log.warn("天气API返回异常: code={}", code);
                    return null;
                }

                JSONObject now = json.getJSONObject("now");
                if (now == null) return null;

                var weather = WeatherVO.builder()
                        .temp(parseInt(now.getString("temp")))
                        .feelsLike(parseInt(now.getString("feelsLike")))
                        .conditionDesc(now.getString("text"))
                        .humidity(parseInt(now.getString("humidity")))
                        .windLevel(now.getString("windScale") + "级")
                        .build();

                log.info("天气获取成功: {}℃ {} [{}]", weather.getTemp(), weather.getConditionDesc(), cityId);
                return weather;
            }

        } catch (Exception e) {
            log.error("调用天气API失败: {}", e.getMessage());
        }
        return null;
    }

    private Integer parseInt(String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
