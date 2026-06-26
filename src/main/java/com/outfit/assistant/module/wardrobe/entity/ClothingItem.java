package com.outfit.assistant.module.wardrobe.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 衣物单品
 */
@Data
@TableName("clothing_item")
public class ClothingItem {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 所属用户 */
    private Long userId;

    /** 衣物名称 */
    private String name;

    /** 分类ID */
    private Integer categoryId;

    /** 品牌 */
    private String brand;

    /** 颜色(十六进制) */
    private String color;

    /** 颜色名称 */
    private String colorName;

    /** 材质 */
    private String material;

    /** 风格标签: 休闲/商务/运动等，逗号分隔 */
    private String styleTags;

    /** 适用季节: 1-春 2-夏 3-秋 4-冬 0-四季 */
    private Integer season;

    /** 购买价格(分) */
    private BigDecimal price;

    /** 购买日期 */
    private LocalDate purchaseDate;

    /** 图片URL */
    private String imageUrl;

    /** 衣物描述/备注 */
    private String description;

    /** 穿着次数 */
    private Integer wearCount;

    /** 喜爱指数 1-5 */
    private Integer favoriteLevel;

    /** 状态: 0-在柜 1-丢弃 2-捐赠 3-暂存 */
    private Integer status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    @TableLogic
    private Integer deleted;
}
