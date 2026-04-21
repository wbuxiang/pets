package com.qijun.petboard.petsystem.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.qijun.petboard.petsystem.common.Result;
import com.qijun.petboard.petsystem.entity.ChatMessage;
import com.qijun.petboard.petsystem.service.ChatService;
import com.qijun.petboard.petsystem.util.JwtUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * IM聊天控制器
 */
@Tag(name = "IM聊天")
@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;
    private final JwtUtil jwtUtil;

    @Operation(summary = "发送消息")
    @PostMapping("/send")
    public Result<ChatMessage> sendMessage(@RequestBody ChatMessage message, HttpServletRequest request) {
        Long userId = jwtUtil.getUserIdFromRequest(request);
        message.setSenderId(userId);
        return Result.ok(chatService.sendMessage(message));
    }

    @Operation(summary = "获取两人之间的聊天记录")
    @GetMapping("/history/{receiverId}")
    public Result<List<ChatMessage>> getChatHistory(
            @PathVariable Long receiverId,
            @RequestParam(defaultValue = "50") int limit,
            HttpServletRequest request) {
        Long userId = jwtUtil.getUserIdFromRequest(request);
        return Result.ok(chatService.getChatHistory(userId, receiverId, limit));
    }

    @Operation(summary = "获取订单相关的聊天记录")
    @GetMapping("/order/{orderId}")
    public Result<List<ChatMessage>> getOrderChatHistory(
            @PathVariable Long orderId,
            @RequestParam(defaultValue = "50") int limit) {
        return Result.ok(chatService.getOrderChatHistory(orderId, limit));
    }

    @Operation(summary = "标记消息为已读")
    @PutMapping("/read/{messageId}")
    public Result<Void> markAsRead(@PathVariable Long messageId) {
        chatService.markAsRead(messageId);
        return Result.ok();
    }

    @Operation(summary = "获取未读消息数")
    @GetMapping("/unread-count")
    public Result<Long> getUnreadCount(HttpServletRequest request) {
        Long userId = jwtUtil.getUserIdFromRequest(request);
        return Result.ok(chatService.getUnreadCount(userId));
    }

    @Operation(summary = "分页查询我的聊天记录")
    @GetMapping("/my-history")
    public Result<Page<ChatMessage>> getMyChatHistory(
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "20") int size,
            HttpServletRequest request) {
        Long userId = jwtUtil.getUserIdFromRequest(request);
        return Result.ok(chatService.getUserChatHistory(userId, current, size));
    }
}
