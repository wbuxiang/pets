package com.qijun.petboard.petsystem.service;

import com.qijun.petboard.petsystem.entity.HealthCheckLog;

import java.util.List;

/**
 * 健康检测服务接口
 */
public interface HealthCheckLogService {

    /**
     * 创建健康检测记录
     */
    HealthCheckLog createHealthCheck(HealthCheckLog log);

    /**
     * 查询订单的健康检测记录列表
     */
    List<HealthCheckLog> getOrderHealthChecks(Long orderId);

    /**
     * 查询异常检测记录
     */
    List<HealthCheckLog> getAbnormalChecks(Long orderId);

    /**
     * 查询健康检测详情
     */
    HealthCheckLog getHealthCheckById(Long logId);
}
