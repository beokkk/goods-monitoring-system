package com.inventory.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("operation_log")
public class OpLog {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;

    @TableField("username")
    private String userName;

    private String operation;
    private String method;
    private String params;
    private String ip;
    private String status;
    private Long duration;
    private LocalDateTime createTime;

    @TableField(exist = false)
    private String message;

    @TableField(exist = false)
    private String level;

    @TableField(exist = false)
    private String module;
}
