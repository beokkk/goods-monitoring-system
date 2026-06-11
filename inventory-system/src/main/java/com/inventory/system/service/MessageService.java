package com.inventory.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.inventory.system.common.PageResult;
import com.inventory.system.dto.MessageDTO;
import com.inventory.system.entity.Message;

public interface MessageService extends IService<Message> {

    Message sendMessage(Long senderId, MessageDTO dto);

    PageResult<Message> getMyMessages(Long userId, Integer page, Integer size);

    PageResult<Message> getConversation(Long userId, Long otherUserId, Integer page, Integer size);

    void markAsRead(Long userId, Long messageId);

    void markAllAsRead(Long userId);

    Long getUnreadCount(Long userId);

    void recallMessage(Long userId, Long messageId);

    void clearChatHistory(Long userId, Long otherUserId);
}
