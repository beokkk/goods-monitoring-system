package com.inventory.system.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class SaleListingVO {

    private Long id;

    private Long sellerId;

    private String sellerName;

    private Long itemId;

    private String itemName;

    private String title;

    private String description;

    private BigDecimal price;

    private String condition;

    private List<String> images;

    private Boolean negotiable;

    private Integer status;

    private String statusText;

    private String auditRemark;

    private Long auditorId;

    private LocalDateTime auditTime;

    private Integer quantity;

    private Integer viewCount;

    private Integer favoriteCount;

    private Boolean isFavorite;

    private LocalDateTime createTime;
}
