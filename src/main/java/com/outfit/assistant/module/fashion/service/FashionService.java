package com.outfit.assistant.module.fashion.service;

import com.outfit.assistant.module.fashion.dto.FashionNewsVO;

import java.util.List;

public interface FashionService {

    /**
     * 获取资讯列表（分页）
     */
    List<FashionNewsVO> getNewsList(String sourceType, int page, int pageSize);

    /**
     * 获取资讯详情
     */
    FashionNewsVO getNewsDetail(Long newsId);

    /**
     * 获取推荐的资讯
     */
    List<FashionNewsVO> getRecommendedNews(int limit);
}
