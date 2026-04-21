package com.qijun.petboard.petsystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.qijun.petboard.petsystem.entity.BoardingOrder;
import com.qijun.petboard.petsystem.entity.Pet;
import com.qijun.petboard.petsystem.mapper.BoardingOrderMapper;
import com.qijun.petboard.petsystem.mapper.PetMapper;
import com.qijun.petboard.petsystem.service.BoardingOrderService;
import com.qijun.petboard.petsystem.service.WebSocketPushService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 寄养订单服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BoardingOrderServiceImpl implements BoardingOrderService {

    private final BoardingOrderMapper orderMapper;
    private final PetMapper petMapper;
    private final WebSocketPushService webSocketPushService;

    @Override
    @Transactional
    public BoardingOrder createOrder(BoardingOrder order) {
        // 验证宠物是否存在且属于该用户
        Pet pet = petMapper.selectById(order.getPetId());
        if (pet == null) {
            throw new RuntimeException("宠物不存在");
        }
        if (!pet.getUserId().equals(order.getUserId())) {
            throw new RuntimeException("该宠物不属于当前用户");
        }

        // 验证时间
        if (order.getStartTime().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("寄养开始时间不能早于当前时间");
        }
        if (order.getEndTime().isBefore(order.getStartTime())) {
            throw new RuntimeException("寄养结束时间不能早于开始时间");
        }

        // 生成订单编号
        String orderNo = "PB" + System.currentTimeMillis();
        order.setOrderNo(orderNo);
        order.setStatus(0); // 待接单

        orderMapper.insert(order);
        log.info("创建订单成功，orderId={}, orderNo={}, userId={}", order.getId(), orderNo, order.getUserId());

        // 推送新订单通知给商家
        webSocketPushService.pushNewOrderNotification(order.getMerchantId(), order.getId(), orderNo);

        return order;
    }

    @Override
    public BoardingOrder getOrderById(Long orderId) {
        BoardingOrder order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        return order;
    }

    @Override
    public Page<BoardingOrder> getMyOrders(Long userId, int current, int size, Integer status) {
        Page<BoardingOrder> page = new Page<>(current, size);
        LambdaQueryWrapper<BoardingOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BoardingOrder::getUserId, userId);
        if (status != null) {
            wrapper.eq(BoardingOrder::getStatus, status);
        }
        wrapper.orderByDesc(BoardingOrder::getCreateTime);
        return orderMapper.selectPage(page, wrapper);
    }

    @Override
    public Page<BoardingOrder> getMerchantOrders(Long merchantId, int current, int size, Integer status) {
        Page<BoardingOrder> page = new Page<>(current, size);
        LambdaQueryWrapper<BoardingOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BoardingOrder::getMerchantId, merchantId);
        if (status != null) {
            wrapper.eq(BoardingOrder::getStatus, status);
        }
        wrapper.orderByDesc(BoardingOrder::getCreateTime);
        return orderMapper.selectPage(page, wrapper);
    }

    @Override
    @Transactional
    public void cancelOrder(Long orderId, Long userId) {
        BoardingOrder order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (!order.getUserId().equals(userId)) {
            throw new RuntimeException("无权操作该订单");
        }
        if (order.getStatus() != 0 && order.getStatus() != 1) {
            throw new RuntimeException("只能取消待接单或已接单的订单");
        }

        order.setStatus(4); // 已取消
        orderMapper.updateById(order);
        log.info("订单已取消，orderId={}", orderId);
    }

    @Override
    @Transactional
    public void acceptOrder(Long orderId, Long merchantId) {
        BoardingOrder order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (!order.getMerchantId().equals(merchantId)) {
            throw new RuntimeException("无权操作该订单");
        }
        if (order.getStatus() != 0) {
            throw new RuntimeException("只能接待遇接单的订单");
        }

        order.setStatus(1); // 已接单
        orderMapper.updateById(order);
        log.info("商家接单成功，orderId={}, merchantId={}", orderId, merchantId);
    }

    @Override
    @Transactional
    public void rejectOrder(Long orderId, Long merchantId) {
        BoardingOrder order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (!order.getMerchantId().equals(merchantId)) {
            throw new RuntimeException("无权操作该订单");
        }
        if (order.getStatus() != 0) {
            throw new RuntimeException("只能拒接待接单的订单");
        }

        order.setStatus(4); // 已取消
        orderMapper.updateById(order);
        log.info("商家拒单成功，orderId={}, merchantId={}", orderId, merchantId);
    }

    @Override
    @Transactional
    public void startService(Long orderId, Long merchantId) {
        BoardingOrder order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (!order.getMerchantId().equals(merchantId)) {
            throw new RuntimeException("无权操作该订单");
        }
        if (order.getStatus() != 1) {
            throw new RuntimeException("只能开始已接单的订单");
        }

        order.setStatus(2); // 进行中
        orderMapper.updateById(order);
        log.info("订单开始服务，orderId={}", orderId);
    }

    @Override
    @Transactional
    public void completeOrder(Long orderId, Long userId) {
        BoardingOrder order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (!order.getUserId().equals(userId)) {
            throw new RuntimeException("无权操作该订单");
        }
        if (order.getStatus() != 2) {
            throw new RuntimeException("只能完成进行中的订单");
        }

        order.setStatus(3); // 已完成
        orderMapper.updateById(order);
        log.info("订单已完成，orderId={}", orderId);
    }
}
