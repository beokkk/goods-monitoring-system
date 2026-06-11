package com.inventory.system.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class MessageDTO {

    @NotNull(message = "接收方ID不能为空")
    private Long receiverId;

    private Long saleItemId;

    @NotBlank(message = "消息内容不能为空")
    private String content;
}
