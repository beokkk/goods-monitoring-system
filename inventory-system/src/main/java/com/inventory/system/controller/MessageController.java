package com.inventory.system.controller;

import com.inventory.system.common.PageResult;
import com.inventory.system.common.Result;
import com.inventory.system.dto.MessageDTO;
import com.inventory.system.entity.Message;
import com.inventory.system.service.MessageService;
import com.inventory.system.utils.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/message")
public class MessageController {

    @Autowired
    private MessageService messageService;

    @PostMapping
    public Result<Message> sendMessage(@RequestBody @Validated MessageDTO dto) {
        Long userId = SecurityUtils.getCurrentUserId();
        return Result.success(messageService.sendMessage(userId, dto));
    }

    @GetMapping("/my")
    public Result<PageResult<Message>> getMyMessages(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {
        Long userId = SecurityUtils.getCurrentUserId();
        return Result.success(messageService.getMyMessages(userId, page, size));
    }

    @GetMapping("/conversation/{otherUserId}")
    public Result<PageResult<Message>> getConversation(
            @PathVariable Long otherUserId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {
        Long userId = SecurityUtils.getCurrentUserId();
        return Result.success(messageService.getConversation(userId, otherUserId, page, size));
    }

    @PutMapping("/{id}/read")
    public Result<Void> markAsRead(@PathVariable Long id) {
        Long userId = SecurityUtils.getCurrentUserId();
        messageService.markAsRead(userId, id);
        return Result.success();
    }

    @PutMapping("/read-all")
    public Result<Void> markAllAsRead() {
        Long userId = SecurityUtils.getCurrentUserId();
        messageService.markAllAsRead(userId);
        return Result.success();
    }

    @GetMapping("/unread-count")
    public Result<Long> getUnreadCount() {
        Long userId = SecurityUtils.getCurrentUserId();
        return Result.success(messageService.getUnreadCount(userId));
    }

    @DeleteMapping("/{id}/recall")
    public Result<Void> recallMessage(@PathVariable Long id) {
        Long userId = SecurityUtils.getCurrentUserId();
        messageService.recallMessage(userId, id);
        return Result.success();
    }

    @DeleteMapping("/clear/{otherUserId}")
    public Result<Void> clearChatHistory(@PathVariable Long otherUserId) {
        Long userId = SecurityUtils.getCurrentUserId();
        messageService.clearChatHistory(userId, otherUserId);
        return Result.success();
    }
}
