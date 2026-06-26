package com.outfit.assistant.common.result;

import lombok.Data;

import java.util.List;

/**
 * 分页响应体
 */
@Data
public class PageResult<T> {

    private int code;
    private String message;
    private List<T> data;
    private long total;
    private int page;
    private int pageSize;

    public static <T> PageResult<T> success(List<T> data, long total, int page, int pageSize) {
        PageResult<T> r = new PageResult<>();
        r.code = 200;
        r.message = "success";
        r.data = data;
        r.total = total;
        r.page = page;
        r.pageSize = pageSize;
        return r;
    }
}
