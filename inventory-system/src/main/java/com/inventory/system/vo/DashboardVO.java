package com.inventory.system.vo;

import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class DashboardVO {

    private Long totalItems;
    private Long expiringItems;
    private Long expiredItems;
    private Long usedUpItems;
    private Long unreadReminders;
    private List<ItemVO> recentItems;
    private List<ItemVO> expiringSoonItems;
    private List<Map<String, Object>> categoryDistribution;
    private List<Map<String, Object>> locationDistribution;
}
