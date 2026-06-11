package com.inventory.system.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class SaleQueryDTO {

    private String keyword;

    private BigDecimal minPrice;

    private BigDecimal maxPrice;

    private String condition;

    private String sortField;

    private String sortOrder;

    private Integer pageNum = 1;

    private Integer pageSize = 12;

    private Long categoryId;
    private Integer status;
    private Long sellerId;
}
