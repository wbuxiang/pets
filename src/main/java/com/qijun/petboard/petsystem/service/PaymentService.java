package com.qijun.petboard.petsystem.service;

import java.math.BigDecimal;
import java.util.Map;

/**
 * 支付与结算服务接口（模拟实现）
 */
public interface PaymentService {

    /**
     * 创建支付订单
     *
     * @param orderId 寄养订单ID
     * @param userId  用户ID
     * @return 支付信息
     */
    Map<String, Object> createPayment(Long orderId, Long userId);

    /**
     * 模拟支付回调
     *
     * @param paymentNo 支付单号
     * @param success   是否支付成功
     * @return 支付结果
     */
    Map<String, Object> simulatePaymentCallback(String paymentNo, boolean success);

    /**
     * 查询支付状态
     *
     * @param paymentNo 支付单号
     * @return 支付信息
     */
    Map<String, Object> getPaymentStatus(String paymentNo);

    /**
     * 申请退款
     *
     * @param orderId 订单ID
     * @param userId  用户ID
     * @param reason  退款原因
     * @return 退款信息
     */
    Map<String, Object> applyRefund(Long orderId, Long userId, String reason);

    /**
     * 处理退款
     *
     * @param refundNo 退款单号
     * @param approved 是否批准
     * @return 退款结果
     */
    Map<String, Object> processRefund(String refundNo, boolean approved);

    /**
     * 结算额外费用
     *
     * @param orderId     订单ID
     * @param extraAmount 额外金额
     * @param reason      费用说明
     * @return 结算信息
     */
    Map<String, Object> settleExtraCharge(Long orderId, BigDecimal extraAmount, String reason);
}
