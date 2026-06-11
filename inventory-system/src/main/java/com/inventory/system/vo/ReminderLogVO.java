package com.inventory.system.vo;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class ReminderLogVO {

    private Long id;
    private Long userId;
    private Long itemId;
    private String itemName;
    private String message;
    private LocalDate expiryDate;
    private Integer daysRemaining;
    private Integer remindType;
    private String typeText;
    private Integer isRead;
    private LocalDateTime readTime;
    private LocalDateTime createTime;
}

