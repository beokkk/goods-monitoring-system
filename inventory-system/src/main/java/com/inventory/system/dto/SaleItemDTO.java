package com.inventory.system.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

@Data
public class SaleItemDTO {

    private Long id;

    @NotNull(message = "物品ID不能为空")
    private Long itemId;

    @NotBlank(message = "标题不能为空")
    private String title;

    private String description;

    private String imageUrl;

    @NotNull(message = "出售价格不能为空")
    private BigDecimal price;

    private String condition;

    private Integer status;
}
