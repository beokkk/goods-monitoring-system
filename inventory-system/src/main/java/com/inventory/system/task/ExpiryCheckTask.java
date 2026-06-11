package com.inventory.system.task;

import com.inventory.system.service.ReminderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class ExpiryCheckTask {

    @Autowired
    private ReminderService reminderService;

    @Scheduled(cron = "0 0 1 * * ?")
    public void checkExpiry() {
        log.info("Starting daily expiry check task...");
        try {
            reminderService.generateReminders();
            log.info("Daily expiry check task completed successfully");
        } catch (Exception e) {
            log.error("Error during expiry check task: {}", e.getMessage(), e);
        }
    }
}
