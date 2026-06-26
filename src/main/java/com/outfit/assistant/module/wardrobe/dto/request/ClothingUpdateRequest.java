package com.outfit.assistant.module.wardrobe.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Schema(description = "更新衣物请求")
public class ClothingUpdateRequest {

    @Schema(description = "衣物名称")
    private String name;

    @Schema(description = "分类ID")
    private Integer categoryId;

    @Schema(description = "品牌")
    private String brand;

    @Schema(description = "颜色(十六进制)")
    private String color;

    @Schema(description = "颜色名称")
    private String colorName;

    @Schema(description = "材质")
    private String material;

    @Schema(description = "风格标签(逗号分隔)")
    private String styleTags;

    @Schema(description = "适用季节")
    private Integer season;

    @Schema(description = "购买价格(元)")
    private BigDecimal price;

    @Schema(description = "购买日期")
    private LocalDate purchaseDate;

    @Schema(description = "图片URL")
    private String imageUrl;

    @Schema(description = "描述/备注")
    private String description;

    @Schema(description = "喜爱指数 1-5")
    private Integer favoriteLevel;
}
