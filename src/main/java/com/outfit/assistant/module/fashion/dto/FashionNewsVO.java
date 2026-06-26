package com.outfit.assistant.module.fashion.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
@Schema(description = "时尚资讯VO")
public class FashionNewsVO {

    @Schema(description = "资讯ID")
    private Long id;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "摘要")
    private String summary;

    @Schema(description = "封面图")
    private String coverImage;

    @Schema(description = "来源类型")
    private String sourceType;

    @Schema(description = "来源类型中文名")
    private String sourceTypeLabel;

    @Schema(description = "来源名称")
    private String sourceName;

    @Schema(description = "标签")
    private String tags;

    @Schema(description = "浏览量")
    private Integer viewCount;

    @Schema(description = "发布时间")
    private LocalDateTime publishTime;
}
