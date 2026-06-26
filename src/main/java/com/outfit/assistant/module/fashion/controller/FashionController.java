package com.outfit.assistant.module.fashion.controller;

import com.outfit.assistant.common.result.Result;
import com.outfit.assistant.module.fashion.dto.FashionNewsVO;
import com.outfit.assistant.module.fashion.service.FashionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "时尚资讯")
@RestController
@RequestMapping("/fashion")
@RequiredArgsConstructor
public class FashionController {

    private final FashionService fashionService;

    @Operation(summary = "获取资讯列表")
    @GetMapping("/news")
    public Result<List<FashionNewsVO>> getNewsList(
            @RequestParam(required = false) String sourceType,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize) {
        return Result.success(fashionService.getNewsList(sourceType, page, pageSize));
    }

    @Operation(summary = "获取资讯详情")
    @GetMapping("/news/{newsId}")
    public Result<FashionNewsVO> getNewsDetail(@PathVariable Long newsId) {
        return Result.success(fashionService.getNewsDetail(newsId));
    }

    @Operation(summary = "获取推荐资讯")
    @GetMapping("/recommended")
    public Result<List<FashionNewsVO>> getRecommendedNews(
            @RequestParam(defaultValue = "5") int limit) {
        return Result.success(fashionService.getRecommendedNews(limit));
    }
}
