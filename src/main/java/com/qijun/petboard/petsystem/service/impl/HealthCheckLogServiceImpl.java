package com.qijun.petboard.petsystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.qijun.petboard.petsystem.entity.BoardingOrder;
import com.qijun.petboard.petsystem.entity.HealthCheckLog;
import com.qijun.petboard.petsystem.mapper.BoardingOrderMapper;
import com.qijun.petboard.petsystem.mapper.HealthCheckLogMapper;
import com.qijun.petboard.petsystem.service.HealthCheckLogService;
import com.qijun.petboard.petsystem.service.WebSocketPushService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 健康检测服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class HealthCheckLogServiceImpl implements HealthCheckLogService {

    private final HealthCheckLogMapper healthCheckLogMapper;
    private final BoardingOrderMapper orderMapper;
    private final WebSocketPushService webSocketPushService;

    @Override
    public HealthCheckLog createHealthCheck(HealthCheckLog healthLog) {
        // 验证订单是否存在且进行中
        BoardingOrder order = orderMapper.selectById(healthLog.getOrderId());
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (order.getStatus() != 2) {
            throw new RuntimeException("只能为进行中的订单进行检测");
        }

        healthLog.setCheckTime(LocalDateTime.now());
        healthCheckLogMapper.insert(healthLog);

        // 如果异常，推送预警通知
        if (healthLog.getIsAbnormal() == 1) {
            log.warn("⚠️ 发现健康异常！orderId={}, description={}", healthLog.getOrderId(), healthLog.getAbnormalDescription());

            // 推送WebSocket预警
            String alertMsg = String.format("宠物健康异常：体温%s℃，精神状态%s",
                    healthLog.getTemperature(),
                    getSpiritDescription(healthLog.getSpirit()));
            webSocketPushService.pushHealthAlertNotification(healthLog.getOrderId(), alertMsg);
        }

        log.info("创建健康检测记录成功，logId={}, orderId={}, isAbnormal={}", healthLog.getId(), healthLog.getOrderId(), healthLog.getIsAbnormal());
        return healthLog;
    }

    @Override
    public List<HealthCheckLog> getOrderHealthChecks(Long orderId) {
        LambdaQueryWrapper<HealthCheckLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(HealthCheckLog::getOrderId, orderId)
                .orderByDesc(HealthCheckLog::getCheckTime);
        return healthCheckLogMapper.selectList(wrapper);
    }

    @Override
    public List<HealthCheckLog> getAbnormalChecks(Long orderId) {
        LambdaQueryWrapper<HealthCheckLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(HealthCheckLog::getOrderId, orderId)
                .eq(HealthCheckLog::getIsAbnormal, 1)
                .orderByDesc(HealthCheckLog::getCheckTime);
        return healthCheckLogMapper.selectList(wrapper);
    }

    @Override
    public HealthCheckLog getHealthCheckById(Long logId) {
        HealthCheckLog healthLog = healthCheckLogMapper.selectById(logId);
        if (healthLog == null) {
            throw new RuntimeException("健康检测记录不存在");
        }
        return healthLog;
    }

    /**
     * 获取精神状态描述
     */
    private String getSpiritDescription(Integer spirit) {
        if (spirit == null) return "未知";
        return switch (spirit) {
            case 1 -> "活跃";
            case 2 -> "正常";
            case 3 -> "萎靡";
            default -> "未知";
        };
    }
}
