package com.inventory.system.service;

import com.inventory.system.common.PageResult;
import com.inventory.system.vo.ReminderLogVO;

import java.util.List;

public interface ReminderService {

    List<ReminderLogVO> getReminderList(Long userId);

    Long getUnreadCount(Long userId);

    void markAsRead(Long userId, Long reminderId);

    void markAllAsRead(Long userId);

    void generateReminders();
}
