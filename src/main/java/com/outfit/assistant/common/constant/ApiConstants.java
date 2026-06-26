package com.outfit.assistant.common.constant;

/**
 * API常量
 */
public interface ApiConstants {

    String HEADER_AUTH = "Authorization";

    String WECHAT_LOGIN_URL = "https://api.weixin.qq.com/sns/jscode2session";

    String WEATHER_API_TYPE = "weather";
    String WEATHER_3DAY = "3d";

    interface RedisKey {
        String PREFIX = "outfit:";
        String WEATHER_CACHE = PREFIX + "weather:";
        String USER_TOKEN = PREFIX + "token:";
        String RECOMMENDATION_CACHE = PREFIX + "recommend:";

        static String weatherKey(String cityId) {
            return WEATHER_CACHE + cityId;
        }

        static String tokenKey(String token) {
            return USER_TOKEN + token;
        }
    }
}
