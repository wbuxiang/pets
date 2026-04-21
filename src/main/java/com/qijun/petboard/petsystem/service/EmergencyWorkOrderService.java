package com.qijun.petboard.petsystem.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.qijun.petboard.petsystem.entity.EmergencyWorkOrder;

/**
 * 应急工单服务接口
 */
public interface EmergencyWorkOrderService {

    /**
     * 创建应急工单（用户申请退款/投诉，系统自动创建）
     */
    EmergencyWorkOrder createWorkOrder(EmergencyWorkOrder workOrder);

    /**
     * 更新工单状态（管理员处理）
     */
    EmergencyWorkOrder updateWorkOrderStatus(Long workOrderId, Integer status, String handleResult);

    /**
     * 查询工单详情
     */
    EmergencyWorkOrder getWorkOrderById(Long workOrderId);

    /**
     * 分页查询工单列表（管理员）
     */
    Page<EmergencyWorkOrder> getAllWorkOrders(Integer status, Integer type, int current, int size);

    /**
     * 查询用户/商家的工单列表
     */
    Page<EmergencyWorkOrder> getUserWorkOrders(Long userId, Integer role, int current, int size);
}
