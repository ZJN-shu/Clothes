package com.outfit.assistant.module.wardrobe.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "衣物信息VO")
public class ClothingItemVO {

    @Schema(description = "衣物ID")
    private Long id;

    @Schema(description = "衣物名称")
    private String name;

    @Schema(description = "分类ID")
    private Integer categoryId;

    @Schema(description = "分类名称")
    private String categoryName;

    @Schema(description = "品牌")
    private String brand;

    @Schema(description = "颜色(十六进制)")
    private String color;

    @Schema(description = "颜色名称")
    private String colorName;

    @Schema(description = "材质")
    private String material;

    @Schema(description = "风格标签")
    private String styleTags;

    @Schema(description = "适用季节: 1-春 2-夏 3-秋 4-冬 0-四季")
    private Integer season;

    @Schema(description = "购买价格(元)")
    private BigDecimal price;

    @Schema(description = "购买日期")
    private LocalDate purchaseDate;

    @Schema(description = "图片URL")
    private String imageUrl;

    @Schema(description = "穿着次数")
    private Integer wearCount;

    @Schema(description = "喜爱指数 1-5")
    private Integer favoriteLevel;

    @Schema(description = "描述")
    private String description;

    @Schema(description = "创建时间")
    private LocalDateTime createdAt;
}
