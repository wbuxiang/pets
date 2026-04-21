package com.qijun.petboard.petsystem.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.qijun.petboard.petsystem.entity.BoardingOrder;

/**
 * 寄养订单服务接口
 */
public interface BoardingOrderService {

    /**
     * 创建寄养订单
     */
    BoardingOrder createOrder(BoardingOrder order);

    /**
     * 查询订单详情
     */
    BoardingOrder getOrderById(Long orderId);

    /**
     * 分页查询我的订单列表
     */
    Page<BoardingOrder> getMyOrders(Long userId, int current, int size, Integer status);

    /**
     * 分页查询商家订单列表
     */
    Page<BoardingOrder> getMerchantOrders(Long merchantId, int current, int size, Integer status);

    /**
     * 取消订单
     */
    void cancelOrder(Long orderId, Long userId);

    /**
     * 商家接单
     */
    void acceptOrder(Long orderId, Long merchantId);

    /**
     * 商家拒单
     */
    void rejectOrder(Long orderId, Long merchantId);

    /**
     * 开始服务（订单状态改为进行中）
     */
    void startService(Long orderId, Long merchantId);

    /**
     * 完成订单
     */
    void completeOrder(Long orderId, Long userId);
}
