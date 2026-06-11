package com.inventory.system.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("sale_listing")
public class SaleListing implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("seller_id")
    private Long sellerId;

    @TableField("item_id")
    private Long itemId;

    private String title;

    private String description;

    private BigDecimal price;

    @TableField("`condition`")
    private String condition;

    private String images;

    private Integer negotiable;

    private Integer status;

    @TableField("audit_remark")
    private String auditRemark;

    @TableField("auditor_id")
    private Long auditorId;

    @TableField("audit_time")
    private LocalDateTime auditTime;

    private Integer quantity;

    @TableField("view_count")
    private Integer viewCount;

    @TableField("favorite_count")
    private Integer favoriteCount;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}
