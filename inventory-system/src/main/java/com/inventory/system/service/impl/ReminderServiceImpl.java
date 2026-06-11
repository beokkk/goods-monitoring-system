package com.inventory.system.service.impl;

import com.inventory.system.common.Constants;
import com.inventory.system.entity.Category;
import com.inventory.system.entity.Item;
import com.inventory.system.entity.ReminderLog;
import com.inventory.system.mapper.CategoryMapper;
import com.inventory.system.mapper.ItemMapper;
import com.inventory.system.mapper.ReminderLogMapper;
import com.inventory.system.service.ReminderService;
import com.inventory.system.vo.ReminderLogVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ReminderServiceImpl implements ReminderService {

    @Autowired
    private ReminderLogMapper reminderLogMapper;

    @Autowired
    private ItemMapper itemMapper;

    @Autowired
    private CategoryMapper categoryMapper;

    @Override
    public List<ReminderLogVO> getReminderList(Long userId) {
        List<ReminderLog> logs = reminderLogMapper.selectByUserId(userId);
        return logs.stream().map(this::convertToVO).collect(Collectors.toList());
    }

    @Override
    public Long getUnreadCount(Long userId) {
        return reminderLogMapper.countUnreadByUserId(userId);
    }

    @Override
    @Transactional
    public void markAsRead(Long userId, Long reminderId) {
        ReminderLog log = reminderLogMapper.selectById(reminderId);
        if (log == null || !log.getUserId().equals(userId)) {
            throw new RuntimeException("提醒记录不存在或无权限");
        }
        reminderLogMapper.markAsRead(reminderId, userId);
    }

    @Override
    @Transactional
    public void markAllAsRead(Long userId) {
        reminderLogMapper.markAllAsRead(userId);
    }

    @Override
    @Transactional
    public void generateReminders() {
        LocalDate today = LocalDate.now();
        List<Item> items = itemMapper.selectAllActiveItems();

        for (Item item : items) {
            if (item.getStatus() == Constants.STATUS_USED_UP || item.getStatus() == Constants.STATUS_DISCARDED) {
                continue;
            }

            LocalDate expiryDate = item.getExpiryDate();
            long daysRemaining = ChronoUnit.DAYS.between(today, expiryDate);

            Integer remindDays = item.getRemindDays();
            if (remindDays == null) {
                Category category = categoryMapper.selectById(item.getCategoryId());
                remindDays = category != null ? category.getDefaultRemindDays() : 30;
            }

            if (expiryDate.isBefore(today)) {
                createReminder(item, "已过期", 3);
                item.setStatus(Constants.STATUS_EXPIRED);
                itemMapper.updateById(item);
            } else if (daysRemaining <= remindDays) {
                createReminder(item, "即将过期，还剩" + daysRemaining + "天", 2);
                item.setStatus(Constants.STATUS_EXPIRING);
                itemMapper.updateById(item);
            }
        }
    }

    private void createReminder(Item item, String message, Integer type) {
        Long count = reminderLogMapper.countByItemIdAndType(item.getId(), type);
        if (count > 0) {
            return;
        }

        ReminderLog log = new ReminderLog();
        log.setUserId(item.getUserId());
        log.setItemId(item.getId());
        log.setItemName(item.getName());
        log.setMessage(message);
        log.setRemindType(type);
        log.setIsRead(0);
        reminderLogMapper.insert(log);
    }

    private ReminderLogVO convertToVO(ReminderLog log) {
        ReminderLogVO vo = new ReminderLogVO();
        BeanUtils.copyProperties(log, vo);
        Integer type = log.getRemindType();
        if (type == 1) {
            vo.setTypeText("系统通知");
        } else if (type == 2) {
            vo.setTypeText("临期提醒");
        } else {
            vo.setTypeText("过期提醒");
        }
        return vo;
    }


}
