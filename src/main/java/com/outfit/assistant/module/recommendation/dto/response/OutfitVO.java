package com.outfit.assistant.module.recommendation.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "穿搭方案VO")
public class OutfitVO {

    @Schema(description = "方案名称", example = "简约通勤Look")
    private String name;

    @Schema(description = "方案描述")
    private String description;

    @Schema(description = "单品列表")
    private List<OutfitItemVO> items;

    @Schema(description = "风格标签")
    private List<String> styleTags;

    @Schema(description = "适合场景说明")
    private String occasionNote;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "穿搭单品")
    public static class OutfitItemVO {

        @Schema(description = "衣物ID")
        private Long clothingId;

        @Schema(description = "衣物名称")
        private String name;

        @Schema(description = "分类名")
        private String categoryName;

        @Schema(description = "颜色")
        private String colorName;

        @Schema(description = "颜色值")
        private String color;

        @Schema(description = "图片URL")
        private String imageUrl;

        @Schema(description = "品牌")
        private String brand;

        @Schema(description = "角色: top-上装 bottom-下装 outer-外套 shoes-鞋 accessory-配饰")
        private String role;
    }
}
