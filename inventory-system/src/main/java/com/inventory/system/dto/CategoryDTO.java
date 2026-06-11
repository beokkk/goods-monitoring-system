package com.inventory.system.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class CategoryDTO {

    private Long id;

    @NotBlank(message = "分类名称不能为空")
    private String name;

    private String icon;

    private Integer defaultRemindDays;

    private Integer sortOrder;
}
