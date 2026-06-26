package com.outfit.assistant.agent.core;

/**
 * 用户意图类型
 */
public enum IntentType {

    /** 穿搭推荐 */
    OUTFIT_RECOMMEND,

    /** 穿搭评价 */
    OUTFIT_EVALUATE,

    /** 衣柜管理 */
    WARDROBE_MANAGE,

    /** 天气查询 */
    WEATHER_QUERY,

    /** 时尚资讯 */
    FASHION_NEWS,

    /** 闲聊 */
    CHAT,

    /** 未知 */
    UNKNOWN
}
