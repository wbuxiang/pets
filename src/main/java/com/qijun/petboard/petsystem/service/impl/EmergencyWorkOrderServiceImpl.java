package com.qijun.petboard.petsystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.qijun.petboard.petsystem.entity.BoardingOrder;
import com.qijun.petboard.petsystem.entity.EmergencyWorkOrder;
import com.qijun.petboard.petsystem.mapper.BoardingOrderMapper;
import com.qijun.petboard.petsystem.mapper.EmergencyWorkOrderMapper;
import com.qijun.petboard.petsystem.service.EmergencyWorkOrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 应急工单服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EmergencyWorkOrderServiceImpl implements EmergencyWorkOrderService {

    private final EmergencyWorkOrderMapper workOrderMapper;
    private final BoardingOrderMapper orderMapper;

    @Override
    @Transactional
    public EmergencyWorkOrder createWorkOrder(EmergencyWorkOrder workOrder) {
        // 验证订单是否存在
        BoardingOrder order = orderMapper.selectById(workOrder.getOrderId());
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }

        workOrder.setStatus(0); // 待处理
        workOrder.setCreateTime(LocalDateTime.now());
        workOrderMapper.insert(workOrder);

        log.info("创建应急工单成功，workOrderId={}, type={}, orderId={}",
                workOrder.getId(), workOrder.getType(), workOrder.getOrderId());

        return workOrder;
    }

    @Override
    @Transactional
    public EmergencyWorkOrder updateWorkOrderStatus(Long workOrderId, Integer status, String handleResult) {
        EmergencyWorkOrder workOrder = workOrderMapper.selectById(workOrderId);
        if (workOrder == null) {
            throw new RuntimeException("工单不存在");
        }

        workOrder.setStatus(status);
        workOrder.setHandleResult(handleResult);
        workOrder.setUpdateTime(LocalDateTime.now());
        workOrderMapper.updateById(workOrder);

        log.info("更新工单状态成功，workOrderId={}, newStatus={}", workOrderId, status);

        // 如果是退款工单且同意退款，更新订单状态
        if (workOrder.getType() == 2 && status == 2) {
            BoardingOrder order = orderMapper.selectById(workOrder.getOrderId());
            if (order != null) {
                order.setStatus(4); // 已取消
                orderMapper.updateById(order);
                log.info("退款成功，订单已取消，orderId={}", order.getId());
            }
        }

        return workOrderMapper.selectById(workOrderId);
    }

    @Override
    public EmergencyWorkOrder getWorkOrderById(Long workOrderId) {
        EmergencyWorkOrder workOrder = workOrderMapper.selectById(workOrderId);
        if (workOrder == null) {
            throw new RuntimeException("工单不存在");
        }
        return workOrder;
    }

    @Override
    public Page<EmergencyWorkOrder> getAllWorkOrders(Integer status, Integer type, int current, int size) {
        Page<EmergencyWorkOrder> page = new Page<>(current, size);
        LambdaQueryWrapper<EmergencyWorkOrder> wrapper = new LambdaQueryWrapper<>();

        if (status != null) {
            wrapper.eq(EmergencyWorkOrder::getStatus, status);
        }
        if (type != null) {
            wrapper.eq(EmergencyWorkOrder::getType, type);
        }

        wrapper.orderByDesc(EmergencyWorkOrder::getCreateTime);

        return workOrderMapper.selectPage(page, wrapper);
    }

    @Override
    public Page<EmergencyWorkOrder> getUserWorkOrders(Long userId, Integer role, int current, int size) {
        Page<EmergencyWorkOrder> page = new Page<>(current, size);
        LambdaQueryWrapper<EmergencyWorkOrder> wrapper = new LambdaQueryWrapper<>();

        // role: 1-用户，2-商家
        if (role == 1) {
            // 查询用户的订单相关的工单
            wrapper.eq(EmergencyWorkOrder::getUserId, userId);
        } else {
            // 查询商家相关的工单（需要通过订单关联）
            // 这里简化处理，实际应该通过订单表关联
            wrapper.eq(EmergencyWorkOrder::getUserId, userId);
        }

        wrapper.orderByDesc(EmergencyWorkOrder::getCreateTime);

        return workOrderMapper.selectPage(page, wrapper);
    }
}
