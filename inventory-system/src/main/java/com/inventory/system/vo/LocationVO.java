package com.inventory.system.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class LocationVO {

    private Long id;
    private String name;
    private String description;
    private Long userId;
    private LocalDateTime createTime;
}
