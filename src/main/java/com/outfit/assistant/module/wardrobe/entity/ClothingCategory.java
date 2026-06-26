package com.outfit.assistant.module.wardrobe.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 衣物分类字典
 */
@Data
@TableName("clothing_category")
public class ClothingCategory {

    @TableId(type = IdType.AUTO)
    private Integer id;

    /** 分类名称: 外套/上衣/裤装/裙装/鞋/配饰 */
    private String name;

    /** 父分类ID */
    private Integer parentId;

    /** 排序号 */
    private Integer sortOrder;

    /** 分类图标 */
    private String iconUrl;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
