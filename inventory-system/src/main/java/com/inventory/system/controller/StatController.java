package com.inventory.system.controller;

import com.inventory.system.common.Result;
import com.inventory.system.mapper.ItemMapper;
import com.inventory.system.utils.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.*;

@RestController
@RequestMapping("/stat")
public class StatController {

    @Autowired
    private ItemMapper itemMapper;

    @GetMapping("/dashboard")
    public Result<?> getDashboard() {
        Long userId = SecurityUtils.getCurrentUserId();

        Map<String, Object> data = new HashMap<>();
        data.put("totalItems", itemMapper.countActiveItems(userId));
        data.put("expiringItems", itemMapper.countExpiringItems(userId));
        data.put("expiredItems", itemMapper.countExpiredItems(userId));

        return Result.success(data);
    }

    @GetMapping("/category-distribution")
    public Result<?> getCategoryDistribution() {
        Long userId = SecurityUtils.getCurrentUserId();
        List<Map<String, Object>> data = itemMapper.getCategoryDistribution(userId);
        return Result.success(data);
    }

    @GetMapping("/location-distribution")
    public Result<?> getLocationDistribution() {
        Long userId = SecurityUtils.getCurrentUserId();
        List<Map<String, Object>> data = itemMapper.getLocationDistribution(userId);
        return Result.success(data);
    }

    @GetMapping("/expiry-trend")
    public Result<?> getExpiryTrend() {
        Long userId = SecurityUtils.getCurrentUserId();
        List<Map<String, Object>> rawData = itemMapper.getExpiryTrend(userId);

        Map<String, Integer> dateCountMap = new LinkedHashMap<>();
        for (int i = 0; i < 30; i++) {
            LocalDate date = LocalDate.now().plusDays(i);
            dateCountMap.put(date.getMonthValue() + "/" + date.getDayOfMonth(), 0);
        }

        for (Map<String, Object> row : rawData) {
            LocalDate date = LocalDate.parse(row.get("date").toString());
            String key = date.getMonthValue() + "/" + date.getDayOfMonth();
            if (dateCountMap.containsKey(key)) {
                dateCountMap.put(key, ((Number) row.get("count")).intValue());
            }
        }

        List<Map<String, Object>> result = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : dateCountMap.entrySet()) {
            Map<String, Object> item = new HashMap<>();
            item.put("date", entry.getKey());
            item.put("count", entry.getValue());
            result.add(item);
        }

        return Result.success(result);
    }
}
