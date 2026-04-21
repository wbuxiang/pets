package com.qijun.petboard.petsystem.service.impl;

import com.qijun.petboard.petsystem.entity.BoardingOrder;
import com.qijun.petboard.petsystem.entity.ExtraCharge;
import com.qijun.petboard.petsystem.mapper.BoardingOrderMapper;
import com.qijun.petboard.petsystem.mapper.ExtraChargeMapper;
import com.qijun.petboard.petsystem.service.PaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 支付与结算服务实现（模拟）
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private final BoardingOrderMapper orderMapper;
    private final ExtraChargeMapper extraChargeMapper;

    @Override
    @Transactional
    public Map<String, Object> createPayment(Long orderId, Long userId) {
        BoardingOrder order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }

        if (!order.getUserId().equals(userId)) {
            throw new RuntimeException("无权操作该订单");
        }

        if (order.getStatus() < 0 || order.getStatus() > 2) {
            throw new RuntimeException("订单状态不允许支付");
        }

        // 生成支付单号
        String paymentNo = "PAY" + System.currentTimeMillis();

        // 计算总金额（订单价+额外费用）
        BigDecimal totalAmount = order.getTotalPrice();

        // 组装支付信息
        Map<String, Object> paymentInfo = new HashMap<>();
        paymentInfo.put("paymentNo", paymentNo);
        paymentInfo.put("orderId", orderId);
        paymentInfo.put("orderNo", order.getOrderNo());
        paymentInfo.put("amount", totalAmount);
        paymentInfo.put("status", "PENDING"); // 待支付
        paymentInfo.put("createTime", LocalDateTime.now());
        paymentInfo.put("expireTime", LocalDateTime.now().plusMinutes(30)); // 30分钟支付有效期

        // 模拟支付参数（实际应调用支付宝/微信API）
        paymentInfo.put("payUrl", "https://mock-pay.example.com/pay/" + paymentNo);
        paymentInfo.put("qrCode", "https://mock-pay.example.com/qr/" + paymentNo);

        log.info("创建支付订单成功，paymentNo={}, orderId={}, amount={}", paymentNo, orderId, totalAmount);
        return paymentInfo;
    }

    @Override
    @Transactional
    public Map<String, Object> simulatePaymentCallback(String paymentNo, boolean success) {
        Map<String, Object> result = new HashMap<>();
        result.put("paymentNo", paymentNo);
        result.put("success", success);

        if (success) {
            result.put("status", "PAID");
            result.put("payTime", LocalDateTime.now());
            result.put("message", "支付成功");

            log.info("✅ 模拟支付成功，paymentNo={}", paymentNo);
        } else {
            result.put("status", "FAILED");
            result.put("message", "支付失败");

            log.warn("❌ 模拟支付失败，paymentNo={}", paymentNo);
        }

        return result;
    }

    @Override
    public Map<String, Object> getPaymentStatus(String paymentNo) {
        Map<String, Object> status = new HashMap<>();
        status.put("paymentNo", paymentNo);
        status.put("status", "PAID"); // 模拟已支付
        status.put("amount", new BigDecimal("100.00"));
        status.put("payTime", LocalDateTime.now().minusHours(1));

        log.info("查询支付状态，paymentNo={}", paymentNo);
        return status;
    }

    @Override
    @Transactional
    public Map<String, Object> applyRefund(Long orderId, Long userId, String reason) {
        BoardingOrder order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }

        if (!order.getUserId().equals(userId)) {
            throw new RuntimeException("无权操作该订单");
        }

        // 生成退款单号
        String refundNo = "REF" + System.currentTimeMillis();

        Map<String, Object> refundInfo = new HashMap<>();
        refundInfo.put("refundNo", refundNo);
        refundInfo.put("orderId", orderId);
        refundInfo.put("amount", order.getTotalPrice());
        refundInfo.put("reason", reason);
        refundInfo.put("status", "PENDING"); // 待审核
        refundInfo.put("applyTime", LocalDateTime.now());

        log.info("申请退款成功，refundNo={}, orderId={}, reason={}", refundNo, orderId, reason);
        return refundInfo;
    }

    @Override
    @Transactional
    public Map<String, Object> processRefund(String refundNo, boolean approved) {
        Map<String, Object> result = new HashMap<>();
        result.put("refundNo", refundNo);

        if (approved) {
            result.put("status", "REFUNDED");
            result.put("refundTime", LocalDateTime.now());
            result.put("message", "退款成功，款项已原路返回");

            log.info("✅ 退款成功，refundNo={}", refundNo);
        } else {
            result.put("status", "REJECTED");
            result.put("message", "退款申请被拒绝");

            log.warn("❌ 退款被拒绝，refundNo={}", refundNo);
        }

        return result;
    }

    @Override
    @Transactional
    public Map<String, Object> settleExtraCharge(Long orderId, BigDecimal extraAmount, String reason) {
        BoardingOrder order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }

        // 创建额外费用记录
        ExtraCharge extraCharge = new ExtraCharge();
        extraCharge.setOrderId(orderId);
        extraCharge.setChargeType(1); // 1-送医费用，2-额外用品，3-其他
        extraCharge.setAmount(extraAmount);
        extraCharge.setDescription(reason);
        extraCharge.setStatus(0); // 待支付
        extraChargeMapper.insert(extraCharge);

        Map<String, Object> result = new HashMap<>();
        result.put("chargeId", extraCharge.getId());
        result.put("orderId", orderId);
        result.put("amount", extraAmount);
        result.put("description", reason);
        result.put("status", "PENDING");

        log.info("结算额外费用成功，orderId={}, amount={}, reason={}", orderId, extraAmount, reason);
        return result;
    }
}
