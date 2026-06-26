package com.outfit.assistant.module.wardrobe.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Schema(description = "添加衣物请求")
public class ClothingUploadRequest {

    @NotBlank(message = "衣物名称不能为空")
    @Schema(description = "衣物名称", example = "黑色西装外套")
    private String name;

    @NotNull(message = "分类不能为空")
    @Schema(description = "分类ID", example = "1")
    private Integer categoryId;

    @Schema(description = "品牌", example = "ZARA")
    private String brand;

    @Schema(description = "颜色(十六进制)", example = "#000000")
    private String color;

    @Schema(description = "颜色名称", example = "黑色")
    private String colorName;

    @Schema(description = "材质", example = "羊毛混纺")
    private String material;

    @Schema(description = "风格标签(逗号分隔)", example = "商务,简约")
    private String styleTags;

    @Schema(description = "适用季节: 1-春 2-夏 3-秋 4-冬 0-四季")
    private Integer season;

    @Schema(description = "购买价格(元)")
    private BigDecimal price;

    @Schema(description = "购买日期")
    private LocalDate purchaseDate;

    @Schema(description = "图片URL")
    private String imageUrl;

    @Schema(description = "描述/备注")
    private String description;
}
