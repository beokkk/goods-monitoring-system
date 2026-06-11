package com.inventory.system.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("sale_transaction")
public class SaleTransaction implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("buyer_id")
    private Long buyerId;

    @TableField("seller_id")
    private Long sellerId;

    @TableField("sale_id")
    private Long saleId;

    @TableField("item_id")
    private Long itemId;

    @TableField("sale_title")
    private String saleTitle;

    private BigDecimal price;

    private Integer quantity;

    private Integer status;

    // 取消类型：0-手动取消，1-超时取消
    @TableField("cancel_type")
    private Integer cancelType;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
