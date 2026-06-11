package com.inventory.system.dto;

import lombok.Data;

@Data
public class UserQueryDTO {

    private String keyword;
    private Integer status;
    private Integer pageNum = 1;
    private Integer pageSize = 10;
}
