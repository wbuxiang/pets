package com.qijun.petboard.petsystem.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * WebSocket消息推送服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WebSocketPushService {

    private final SimpMessagingTemplate messagingTemplate;

    /**
     * 向指定用户推送消息
     *
     * @param userId      用户ID
     * @param destination 目标路径（如 /queue/notifications）
     * @param message     消息内容
     */
    public void pushToUser(Long userId, String destination, Object message) {
        try {
            messagingTemplate.convertAndSendToUser(
                    String.valueOf(userId),
                    destination,
                    message
            );
            log.info("WebSocket推送成功，userId={}, destination={}", userId, destination);
        } catch (Exception e) {
            log.error("WebSocket推送失败，userId={}, destination={}, error={}",
                    userId, destination, e.getMessage());
        }
    }

    /**
     * 广播消息（所有订阅的客户端）
     *
     * @param destination 目标路径（如 /topic/announcements）
     * @param message     消息内容
     */
    public void broadcast(String destination, Object message) {
        try {
            messagingTemplate.convertAndSend(destination, message);
            log.info("WebSocket广播成功，destination={}", destination);
        } catch (Exception e) {
            log.error("WebSocket广播失败，destination={}, error={}",
                    destination, e.getMessage());
        }
    }

    /**
     * 推送新订单通知（商家端）
     *
     * @param merchantId 商家ID
     * @param orderId    订单ID
     * @param orderNo    订单编号
     */
    public void pushNewOrderNotification(Long merchantId, Long orderId, String orderNo) {
        Map<String, Object> notification = new HashMap<>();
        notification.put("type", "NEW_ORDER");
        notification.put("orderId", orderId);
        notification.put("orderNo", orderNo);
        notification.put("message", "您有新的订单，请及时处理");
        notification.put("timestamp", System.currentTimeMillis());

        pushToUser(merchantId, "/queue/notifications", notification);
        log.info("新订单通知推送成功，merchantId={}, orderNo={}", merchantId, orderNo);
    }

    /**
     * 推送健康异常预警（管理员端）
     *
     * @param orderId     订单ID
     * @param description 异常描述
     */
    public void pushHealthAlertNotification(Long orderId, String description) {
        Map<String, Object> alert = new HashMap<>();
        alert.put("type", "HEALTH_ALERT");
        alert.put("orderId", orderId);
        alert.put("description", description);
        alert.put("message", "宠物健康异常预警，请立即处理");
        alert.put("timestamp", System.currentTimeMillis());

        // 推送给所有管理员（广播）
        broadcast("/topic/admin/alerts", alert);
        log.info("健康异常预警推送成功，orderId={}", orderId);
    }

    /**
     * 推送订单状态变更通知（用户端）
     *
     * @param userId  用户ID
     * @param orderId 订单ID
     * @param status  订单状态
     * @param message 状态说明
     */
    public void pushOrderStatusNotification(Long userId, Long orderId, Integer status, String message) {
        Map<String, Object> notification = new HashMap<>();
        notification.put("type", "ORDER_STATUS_CHANGE");
        notification.put("orderId", orderId);
        notification.put("status", status);
        notification.put("message", message);
        notification.put("timestamp", System.currentTimeMillis());

        pushToUser(userId, "/queue/notifications", notification);
        log.info("订单状态变更通知推送成功，userId={}, orderId={}, status={}", userId, orderId, status);
    }

    /**
     * 推送应急工单通知（管理员端）
     *
     * @param workOrderId   工单ID
     * @param workOrderType 工单类型
     * @param description   工单描述
     */
    public void pushWorkOrderNotification(Long workOrderId, Integer workOrderType, String description) {
        Map<String, Object> notification = new HashMap<>();
        notification.put("type", "WORK_ORDER");
        notification.put("workOrderId", workOrderId);
        notification.put("workOrderType", workOrderType);
        notification.put("description", description);
        notification.put("message", "新的应急工单，请及时处理");
        notification.put("timestamp", System.currentTimeMillis());

        broadcast("/topic/admin/workorders", notification);
        log.info("应急工单通知推送成功，workOrderId={}", workOrderId);
    }

    /**
     * 推送整改通知（商家端）
     *
     * @param merchantId 商家ID
     * @param reason     整改原因
     * @param deadline   整改期限
     */
    public void pushRectificationNotification(Long merchantId, String reason, String deadline) {
        Map<String, Object> notification = new HashMap<>();
        notification.put("type", "RECTIFICATION");
        notification.put("reason", reason);
        notification.put("deadline", deadline);
        notification.put("message", "收到平台整改通知，请立即处理");
        notification.put("timestamp", System.currentTimeMillis());

        pushToUser(merchantId, "/queue/notifications", notification);
        log.info("整改通知推送成功，merchantId={}", merchantId);
    }
}
