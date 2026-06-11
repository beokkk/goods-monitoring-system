package com.inventory.system.controller;

import com.inventory.system.common.Result;
import com.inventory.system.service.ReminderService;
import com.inventory.system.utils.SecurityUtils;
import com.inventory.system.vo.ReminderLogVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/reminder")
public class ReminderController {

    @Autowired
    private ReminderService reminderService;

    @GetMapping("/list")
    public Result<List<ReminderLogVO>> getReminderList() {
        Long userId = SecurityUtils.getCurrentUserId();
        return Result.success(reminderService.getReminderList(userId));
    }

    @GetMapping("/unread-count")
    public Result<Long> getUnreadCount() {
        Long userId = SecurityUtils.getCurrentUserId();
        return Result.success(reminderService.getUnreadCount(userId));
    }

    @PostMapping("/read/{id}")
    public Result<Void> markAsRead(@PathVariable Long id) {
        Long userId = SecurityUtils.getCurrentUserId();
        reminderService.markAsRead(userId, id);
        return Result.success();
    }

    @PostMapping("/read-all")
    public Result<Void> markAllAsRead() {
        Long userId = SecurityUtils.getCurrentUserId();
        reminderService.markAllAsRead(userId);
        return Result.success();
    }
}
