package com.qijun.petboard.petsystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.qijun.petboard.petsystem.entity.ChatMessage;
import com.qijun.petboard.petsystem.mapper.ChatMessageMapper;
import com.qijun.petboard.petsystem.service.ChatService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * IM聊天服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ChatServiceImpl implements ChatService {

    private final ChatMessageMapper chatMessageMapper;

    @Override
    public ChatMessage sendMessage(ChatMessage message) {
        message.setSendTime(LocalDateTime.now());
        message.setIsRead(0); // 未读
        chatMessageMapper.insert(message);

        log.info("发送消息成功，messageId={}, senderId={}, receiverId={}",
                message.getId(), message.getSenderId(), message.getReceiverId());

        return message;
    }

    @Override
    public List<ChatMessage> getChatHistory(Long userId1, Long userId2, int limit) {
        LambdaQueryWrapper<ChatMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.and(w -> w
                .and(sub -> sub.eq(ChatMessage::getSenderId, userId1).eq(ChatMessage::getReceiverId, userId2))
                .or(sub -> sub.eq(ChatMessage::getSenderId, userId2).eq(ChatMessage::getReceiverId, userId1))
        );
        wrapper.orderByDesc(ChatMessage::getSendTime);
        wrapper.last("LIMIT " + limit);

        List<ChatMessage> messages = chatMessageMapper.selectList(wrapper);

        // 按时间正序排列
        messages.sort((m1, m2) -> m1.getSendTime().compareTo(m2.getSendTime()));

        return messages;
    }

    @Override
    public List<ChatMessage> getOrderChatHistory(Long orderId, int limit) {
        LambdaQueryWrapper<ChatMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ChatMessage::getOrderId, orderId)
                .orderByDesc(ChatMessage::getSendTime)
                .last("LIMIT " + limit);

        List<ChatMessage> messages = chatMessageMapper.selectList(wrapper);
        messages.sort((m1, m2) -> m1.getSendTime().compareTo(m2.getSendTime()));

        return messages;
    }

    @Override
    public void markAsRead(Long messageId) {
        ChatMessage message = chatMessageMapper.selectById(messageId);
        if (message == null) {
            throw new RuntimeException("消息不存在");
        }

        UpdateWrapper<ChatMessage> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id", messageId)
                .set("is_read", 1)
                .set("read_time", LocalDateTime.now());

        chatMessageMapper.update(null, updateWrapper);

        log.info("标记消息已读，messageId={}", messageId);
    }

    @Override
    public Long getUnreadCount(Long userId) {
        LambdaQueryWrapper<ChatMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ChatMessage::getReceiverId, userId)
                .eq(ChatMessage::getIsRead, 0);

        return chatMessageMapper.selectCount(wrapper);
    }

    @Override
    public Page<ChatMessage> getUserChatHistory(Long userId, int current, int size) {
        Page<ChatMessage> page = new Page<>(current, size);
        LambdaQueryWrapper<ChatMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.and(w -> w
                .eq(ChatMessage::getSenderId, userId)
                .or()
                .eq(ChatMessage::getReceiverId, userId)
        );
        wrapper.orderByDesc(ChatMessage::getSendTime);

        return chatMessageMapper.selectPage(page, wrapper);
    }
}
