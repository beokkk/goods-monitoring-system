package com.inventory.system.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("sale_favorite")
public class SaleFavorite implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("user_id")
    private Long userId;

    @TableField("sale_id")
    private Long saleId;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
