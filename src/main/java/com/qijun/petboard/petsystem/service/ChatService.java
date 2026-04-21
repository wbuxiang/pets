package com.qijun.petboard.petsystem.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.qijun.petboard.petsystem.entity.ChatMessage;

import java.util.List;

/**
 * IM聊天服务接口
 */
public interface ChatService {

    /**
     * 发送消息
     */
    ChatMessage sendMessage(ChatMessage message);

    /**
     * 获取两人之间的聊天记录
     */
    List<ChatMessage> getChatHistory(Long userId1, Long userId2, int limit);

    /**
     * 获取订单相关的聊天记录
     */
    List<ChatMessage> getOrderChatHistory(Long orderId, int limit);

    /**
     * 标记消息为已读
     */
    void markAsRead(Long messageId);

    /**
     * 获取未读消息数
     */
    Long getUnreadCount(Long userId);

    /**
     * 分页查询用户的所有聊天记录
     */
    Page<ChatMessage> getUserChatHistory(Long userId, int current, int size);
}
