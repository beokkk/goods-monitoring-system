package com.inventory.system.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("item")
public class Item implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;

    @TableField("category_id")
    private Long categoryId;

    @TableField("location_id")
    private Long locationId;

    @TableField("user_id")
    private Long userId;

    private Integer quantity;

    private String unit;

    @TableField("expiry_date")
    private LocalDate expiryDate;

    @TableField("remind_days")
    private Integer remindDays;

    private Integer status;

    @TableField("purchase_date")
    private LocalDate purchaseDate;

    private BigDecimal price;

    private String brand;

    private String specification;

    private String notes;

    @TableField("image_url")
    private String imageUrl;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    @TableField("deleted")
    private Integer deleted;

    @TableField(exist = false)
    private String categoryName;

    @TableField(exist = false)
    private String locationName;

    @TableField(exist = false)
    private Integer daysRemaining;
}
