package com.inventory.system.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CategoryVO {

    private Long id;
    private String name;
    private String icon;
    private Integer defaultRemindDays;
    private Integer sortOrder;
    private Long userId;
    private LocalDateTime createTime;
}
