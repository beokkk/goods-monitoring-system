package com.inventory.system.dto;

import lombok.Data;

@Data
public class ItemQueryDTO {

    private String keyword;
    private Long categoryId;
    private Long locationId;
    private Integer status;
    private Integer pageNum = 1;
    private Integer pageSize = 10;
}
