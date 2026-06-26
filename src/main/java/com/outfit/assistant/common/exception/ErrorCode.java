package com.outfit.assistant.common.exception;

/**
 * 错误码定义
 */
public enum ErrorCode {

    // ========== 通用 ==========
    SUCCESS(200, "success"),
    FAIL(500, "系统繁忙，请稍后重试"),
    PARAM_ERROR(400, "参数错误"),
    UNAUTHORIZED(401, "未登录或登录已过期"),
    FORBIDDEN(403, "无权限访问"),
    NOT_FOUND(404, "资源不存在"),

    // ========== 用户模块 ==========
    USER_NOT_EXIST(1001, "用户不存在"),
    USER_LOGIN_FAIL(1002, "登录失败"),
    WECHAT_CODE_INVALID(1003, "微信登录凭证无效"),

    // ========== 衣柜模块 ==========
    WARDROBE_ITEM_NOT_FOUND(2001, "衣物不存在"),
    WARDROBE_CATEGORY_INVALID(2002, "衣物分类无效"),
    FILE_UPLOAD_FAIL(2003, "文件上传失败"),
    FILE_SIZE_EXCEED(2004, "文件大小超出限制"),

    // ========== 推荐模块 ==========
    RECOMMENDATION_FAIL(3001, "推荐生成失败"),
    NO_MATCHING_CLOTHES(3002, "当前条件下没有匹配的衣物"),
    LLM_SERVICE_ERROR(3003, "AI服务暂时不可用"),

    // ========== 天气模块 ==========
    WEATHER_QUERY_FAIL(4001, "天气查询失败"),
    WEATHER_API_ERROR(4002, "天气服务异常"),

    // ========== 体质模块 ==========
    BODY_PROFILE_NOT_FOUND(5001, "体质信息不存在"),
    PREFERENCE_NOT_FOUND(5002, "偏好设置不存在");

    private final int code;
    private final String message;

    ErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public int getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}
