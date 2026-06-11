package com.inventory.system.dto;

import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;
import javax.validation.constraints.*;
import java.math.BigDecimal;

@Data
public class ItemDTO {

    private Long id;

    @NotBlank(message = "物品名称不能为空")
    private String name;

    private String categoryId;

    private String brand;

    @NotNull(message = "单价不能为空")
    @DecimalMin(value = "0.0", message = "单价不能小于0")
    private BigDecimal price;

    @NotBlank(message = "保质期不能为空")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private String expiryDate;

    @NotNull(message = "数量不能为空")
    @Min(value = 1, message = "数量不能小于1")
    private Integer quantity;

    private String unit = "个";

    private String locationId;

    private String remark;

    @Min(value = 1, message = "提前提醒天数不能小于1")
    private Integer remindDays = 7;

    private String imageUrl;
}

