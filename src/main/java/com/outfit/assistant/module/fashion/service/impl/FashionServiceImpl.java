package com.outfit.assistant.module.fashion.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.outfit.assistant.module.fashion.dto.FashionNewsVO;
import com.outfit.assistant.module.fashion.entity.FashionNews;
import com.outfit.assistant.module.fashion.mapper.FashionNewsMapper;
import com.outfit.assistant.module.fashion.service.FashionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class FashionServiceImpl implements FashionService {

    private static final Map<String, String> SOURCE_TYPE_LABELS = Map.of(
            "runway", "秀场直击",
            "trend", "潮流趋势",
            "brand", "品牌资讯",
            "discount", "折扣情报"
    );

    private final FashionNewsMapper fashionNewsMapper;

    @Override
    public List<FashionNewsVO> getNewsList(String sourceType, int page, int pageSize) {
        Page<FashionNews> pageParam = new Page<>(page, pageSize);
        LambdaQueryWrapper<FashionNews> wrapper = new LambdaQueryWrapper<FashionNews>()
                .eq(FashionNews::getStatus, 1)
                .eq(sourceType != null, FashionNews::getSourceType, sourceType)
                .orderByDesc(FashionNews::getPublishTime);

        Page<FashionNews> result = fashionNewsMapper.selectPage(pageParam, wrapper);
        return result.getRecords().stream().map(this::toVO).toList();
    }

    @Override
    public FashionNewsVO getNewsDetail(Long newsId) {
        FashionNews news = fashionNewsMapper.selectById(newsId);
        if (news == null) return null;
        // 增加浏览数
        news.setViewCount(news.getViewCount() != null ? news.getViewCount() + 1 : 1);
        fashionNewsMapper.updateById(news);
        return toVO(news);
    }

    @Override
    public List<FashionNewsVO> getRecommendedNews(int limit) {
        Page<FashionNews> page = new Page<>(1, limit);
        LambdaQueryWrapper<FashionNews> wrapper = new LambdaQueryWrapper<FashionNews>()
                .eq(FashionNews::getStatus, 1)
                .orderByDesc(FashionNews::getViewCount, FashionNews::getPublishTime);

        return fashionNewsMapper.selectPage(page, wrapper)
                .getRecords().stream().map(this::toVO).toList();
    }

    private FashionNewsVO toVO(FashionNews news) {
        return FashionNewsVO.builder()
                .id(news.getId())
                .title(news.getTitle())
                .summary(news.getSummary())
                .coverImage(news.getCoverImage())
                .sourceType(news.getSourceType())
                .sourceTypeLabel(SOURCE_TYPE_LABELS.getOrDefault(news.getSourceType(), "其他"))
                .sourceName(news.getSourceName())
                .tags(news.getTags())
                .viewCount(news.getViewCount())
                .publishTime(news.getPublishTime())
                .build();
    }
}
