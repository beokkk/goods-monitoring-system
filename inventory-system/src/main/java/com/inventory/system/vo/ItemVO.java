package com.inventory.system.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class ItemVO {

    private Long id;
    private String name;
    private Long categoryId;
    private String categoryName;
    private Long locationId;
    private String locationName;
    private Integer quantity;
    private String unit;
    private LocalDate expiryDate;
    private Integer remindDays;
    private Integer status;
    private String statusText;
    private Integer daysRemaining;
    private LocalDate purchaseDate;
    private BigDecimal price;
    private String brand;
    private String specification;
    private String notes;
    private String imageUrl;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    // 库存分层字段
    private Integer availableQuantity;    // 可用数量
    private Integer pendingQuantity;      // 待审核数量
    private Integer sellingQuantity;      // 出售中数量
    private Integer soldQuantity;         // 已售出数量
}
