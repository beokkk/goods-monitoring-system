package com.inventory.system.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("message")
public class Message implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("sender_id")
    private Long senderId;

    @TableField("receiver_id")
    private Long receiverId;

    @TableField("sale_item_id")
    private Long saleItemId;

    private String content;

    @TableField("is_read")
    private Integer isRead;

    @TableField("send_time")
    private LocalDateTime sendTime;

    @TableField(exist = false)
    private String senderName;

    @TableField(exist = false)
    private String senderAvatar;

    @TableField(exist = false)
    private String receiverName;

    @TableField(exist = false)
    private String receiverAvatar;

    @TableField(exist = false)
    private String saleItemTitle;
}
