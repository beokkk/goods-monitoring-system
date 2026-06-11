package com.inventory.system.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("sale_item")
public class SaleItem implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("item_id")
    private Long itemId;

    @TableField("seller_id")
    private Long sellerId;

    private String title;

    private String description;

    @TableField("image_url")
    private String imageUrl;

    private BigDecimal price;

    private String condition;

    private Integer status;

    @TableField("publish_time")
    private LocalDateTime publishTime;

    @TableField("sell_time")
    private LocalDateTime sellTime;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;

    @TableField(exist = false)
    private String itemName;

    @TableField(exist = false)
    private String sellerName;

    @TableField(exist = false)
    private String sellerAvatar;
}
