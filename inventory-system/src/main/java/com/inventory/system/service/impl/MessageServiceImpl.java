package com.inventory.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.inventory.system.common.PageResult;
import com.inventory.system.dto.MessageDTO;
import com.inventory.system.entity.Message;
import com.inventory.system.entity.SaleListing;
import com.inventory.system.entity.User;
import com.inventory.system.mapper.MessageMapper;
import com.inventory.system.mapper.SaleListingMapper;
import com.inventory.system.mapper.UserMapper;
import com.inventory.system.service.MessageService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class MessageServiceImpl extends ServiceImpl<MessageMapper, Message> implements MessageService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private SaleListingMapper saleListingMapper;

    @Override
    public Message sendMessage(Long senderId, MessageDTO dto) {
        Message message = new Message();
        BeanUtils.copyProperties(dto, message);
        message.setSenderId(senderId);
        message.setIsRead(0);
        message.setSendTime(LocalDateTime.now());
        save(message);

        return getMessageDetail(message.getId());
    }

    @Override
    public PageResult<Message> getMyMessages(Long userId, Integer page, Integer size) {
        Page<Message> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Message> wrapper = new LambdaQueryWrapper<>();
        wrapper.and(w -> w.eq(Message::getSenderId, userId)
                        .or()
                        .eq(Message::getReceiverId, userId))
                .orderByDesc(Message::getSendTime);

        Page<Message> result = page(pageParam, wrapper);
        fillMessageInfo(result.getRecords());

        return new PageResult<>(result.getTotal(), result.getCurrent(), result.getSize(), result.getRecords());
    }

    @Override
    public PageResult<Message> getConversation(Long userId, Long otherUserId, Integer page, Integer size) {
        Page<Message> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Message> wrapper = new LambdaQueryWrapper<>();
        wrapper.and(w -> w.eq(Message::getSenderId, userId).eq(Message::getReceiverId, otherUserId)
                        .or()
                        .eq(Message::getSenderId, otherUserId).eq(Message::getReceiverId, userId))
                .orderByAsc(Message::getSendTime);

        Page<Message> result = page(pageParam, wrapper);
        fillMessageInfo(result.getRecords());

        return new PageResult<>(result.getTotal(), result.getCurrent(), result.getSize(), result.getRecords());
    }


    @Override
    public void markAsRead(Long userId, Long messageId) {
        Message message = getById(messageId);
        if (message != null && message.getReceiverId().equals(userId)) {
            message.setIsRead(1);
            updateById(message);
        }
    }

    @Override
    public void markAllAsRead(Long userId) {
        LambdaUpdateWrapper<Message> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(Message::getReceiverId, userId)
                .eq(Message::getIsRead, 0)
                .set(Message::getIsRead, 1);
        update(wrapper);
    }

    @Override
    public Long getUnreadCount(Long userId) {
        LambdaQueryWrapper<Message> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Message::getReceiverId, userId)
                .eq(Message::getIsRead, 0);
        return count(wrapper);
    }

    @Override
    public void recallMessage(Long userId, Long messageId) {
        Message message = getById(messageId);
        if (message == null) {
            throw new RuntimeException("消息不存在");
        }
        if (!message.getSenderId().equals(userId)) {
            throw new RuntimeException("只能撤回自己发送的消息");
        }

        long minutesSinceSend = Duration.between(message.getSendTime(), LocalDateTime.now()).toMinutes();
        if (minutesSinceSend > 1) {
            throw new RuntimeException("只能撤回1分钟内的消息");
        }

        removeById(messageId);
    }

    @Override
    public void clearChatHistory(Long userId, Long otherUserId) {
        LambdaQueryWrapper<Message> wrapper = new LambdaQueryWrapper<>();
        wrapper.and(w -> w.eq(Message::getSenderId, userId).eq(Message::getReceiverId, otherUserId)
                .or()
                .eq(Message::getSenderId, otherUserId).eq(Message::getReceiverId, userId));
        remove(wrapper);
    }

    private Message getMessageDetail(Long id) {
        Message message = getById(id);
        if (message == null) {
            throw new RuntimeException("消息不存在");
        }

        User sender = userMapper.selectById(message.getSenderId());
        if (sender != null) {
            message.setSenderName(sender.getNickname() != null ? sender.getNickname() : sender.getUsername());
            message.setSenderAvatar(sender.getAvatar());
        }

        User receiver = userMapper.selectById(message.getReceiverId());
        if (receiver != null) {
            message.setReceiverName(receiver.getNickname() != null ? receiver.getNickname() : receiver.getUsername());
            message.setReceiverAvatar(receiver.getAvatar());
        }

        if (message.getSaleItemId() != null) {
            SaleListing saleListing = saleListingMapper.selectById(message.getSaleItemId());
            if (saleListing != null) {
                message.setSaleItemTitle(saleListing.getTitle());
            }
        }

        return message;
    }

    private void fillMessageInfo(List<Message> list) {
        for (Message message : list) {
            User sender = userMapper.selectById(message.getSenderId());
            if (sender != null) {
                message.setSenderName(sender.getNickname() != null ? sender.getNickname() : sender.getUsername());
                message.setSenderAvatar(sender.getAvatar());
            }

            User receiver = userMapper.selectById(message.getReceiverId());
            if (receiver != null) {
                message.setReceiverName(receiver.getNickname() != null ? receiver.getNickname() : receiver.getUsername());
                message.setReceiverAvatar(receiver.getAvatar());
            }

            if (message.getSaleItemId() != null) {
                SaleListing saleListing = saleListingMapper.selectById(message.getSaleItemId());
                if (saleListing != null) {
                    message.setSaleItemTitle(saleListing.getTitle());
                }
            }
        }
    }
}
