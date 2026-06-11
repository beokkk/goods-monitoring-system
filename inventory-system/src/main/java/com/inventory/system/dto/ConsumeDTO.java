package com.inventory.system.dto;

import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

@Data
public class ConsumeDTO {

    @NotNull(message = "物品ID不能为空")
    private Long itemId;

    @NotNull(message = "消耗数量不能为空")
    @Min(value = 1, message = "消耗数量必须大于0")
    private Integer quantity;

    private String notes;
}
