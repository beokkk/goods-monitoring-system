package com.inventory.system.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AnnouncementVO {

    private Long id;
    private String title;
    private String content;
    private Integer type;
    private String typeText;
    private Integer isTop;
    private LocalDateTime publishTime;
    private Long publisherId;
    private String publisherName;
    private LocalDateTime createTime;
}
