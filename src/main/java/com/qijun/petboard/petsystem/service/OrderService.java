package com.qijun.petboard.petsystem.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.qijun.petboard.petsystem.entity.BoardingOrder;

/**
 * 订单 Service 接口
 */
public interface OrderService extends IService<BoardingOrder> {

    /**
     * 用户创建订单（初始状态为 待接单）
     *
     * @param order 订单信息（userId/merchantId/petId/startTime/endTime/totalPrice/remark）
     * @return 创建成功的订单
     */
    BoardingOrder createOrder(BoardingOrder order);

    /**
     * 商家接单（状态 0→1）
     *
     * @param orderId    订单ID
     * @param merchantId 当前商家的用户ID（用于鉴权）
     * @return 是否成功
     */
    boolean acceptOrder(Long orderId, Long merchantId);

    /**
     * 商家拒单（状态 0→4）
     *
     * @param orderId    订单ID
     * @param merchantId 当前商家的用户ID
     * @return 是否成功
     */
    boolean rejectOrder(Long orderId, Long merchantId);

    /**
     * 用户取消订单（状态 0/1→4）
     *
     * @param orderId 订单ID
     * @param userId  当前用户ID（用于鉴权）
     * @return 是否成功
     */
    boolean cancelOrder(Long orderId, Long userId);

    /**
     * 商家标记订单完成（状态 1/2→3）
     *
     * @param orderId    订单ID
     * @param merchantId 当前商家的用户ID
     * @return 是否成功
     */
    boolean completeOrder(Long orderId, Long merchantId);

    /**
     * 用户查看自己的订单列表（分页）
     *
     * @param userId   用户ID
     * @param status   订单状态（可选筛选，null 表示全部）
     * @param pageNum  页码
     * @param pageSize 每页条数
     * @return 分页结果
     */
    IPage<BoardingOrder> listUserOrders(Long userId, Integer status, int pageNum, int pageSize);

    /**
     * 商家查看属于自己店铺的订单列表（分页，可按状态筛选）
     *
     * @param merchantId 商家用户ID
     * @param status     订单状态（可选筛选，null 表示全部）
     * @param pageNum    页码
     * @param pageSize   每页条数
     * @return 分页结果
     */
    IPage<BoardingOrder> listMerchantOrders(Long merchantId, Integer status, int pageNum, int pageSize);
}
