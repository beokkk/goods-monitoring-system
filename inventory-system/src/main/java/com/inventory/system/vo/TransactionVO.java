package com.inventory.system.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class TransactionVO {

    private Long id;
    private Long buyerId;
    private String buyerName;
    private Long sellerId;
    private String sellerName;
    private Long saleId;
    private String saleTitle;
    private Long itemId;
    private String itemName;
    private BigDecimal price;
    private Integer quantity;
    private Integer status;
    private Integer cancelType;
    private String statusText;
    private LocalDateTime createTime;
}
