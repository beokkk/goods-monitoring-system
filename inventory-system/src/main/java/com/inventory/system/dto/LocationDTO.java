package com.inventory.system.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class LocationDTO {

    private Long id;

    @NotBlank(message = "位置名称不能为空")
    private String name;

    private String description;
}
