package com.qijun.petboard.petsystem.service.impl;

import com.qijun.petboard.petsystem.entity.BoardingOrder;
import com.qijun.petboard.petsystem.mapper.BoardingOrderMapper;
import com.qijun.petboard.petsystem.service.InsuranceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 宠物保险服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class InsuranceServiceImpl implements InsuranceService {

    private final BoardingOrderMapper orderMapper;

    @Override
    @Transactional
    public Map<String, Object> purchaseInsurance(Long orderId, Long userId) {
        BoardingOrder order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }

        if (!order.getUserId().equals(userId)) {
            throw new RuntimeException("无权购买该订单保险");
        }

        if (order.getInsurancePurchased() == 1) {
            throw new RuntimeException("该订单保险已购买");
        }

        // 计算保险费用（订单金额的5%）
        BigDecimal insuranceFee = calculateInsuranceFee(order.getTotalPrice());

        // 生成保单号
        String policyNo = "INS" + System.currentTimeMillis();

        // 更新订单状态：保险已购买
        order.setInsurancePurchased(1);
        order.setInsurancePolicyNo(policyNo);
        orderMapper.updateById(order);

        // 返回保险信息
        Map<String, Object> insuranceInfo = new HashMap<>();
        insuranceInfo.put("orderId", orderId);
        insuranceInfo.put("policyNo", policyNo);
        insuranceInfo.put("insuranceFee", insuranceFee);
        insuranceInfo.put("coverageAmount", insuranceFee.multiply(BigDecimal.valueOf(10))); // 保额为保费的10倍
        insuranceInfo.put("purchaseTime", LocalDateTime.now());
        insuranceInfo.put("effectiveDate", order.getStartTime());
        insuranceInfo.put("expiryDate", order.getEndTime());

        log.info("购买宠物意外险成功，orderId={}, policyNo={}, fee={}", orderId, policyNo, insuranceFee);

        return insuranceInfo;
    }

    @Override
    public BigDecimal calculateInsuranceFee(BigDecimal orderAmount) {
        if (orderAmount == null) {
            return BigDecimal.ZERO;
        }

        // 保险费用 = 订单金额 × 5%
        BigDecimal fee = orderAmount.multiply(new BigDecimal("0.05"));
        return fee.setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public Map<String, Object> getInsuranceStatus(Long orderId) {
        BoardingOrder order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }

        Map<String, Object> status = new HashMap<>();
        status.put("orderId", orderId);
        status.put("insurancePurchased", order.getInsurancePurchased() == 1);
        status.put("policyNo", order.getInsurancePolicyNo());

        if (order.getInsurancePurchased() == 1) {
            BigDecimal insuranceFee = calculateInsuranceFee(order.getTotalPrice());
            status.put("insuranceFee", insuranceFee);
            status.put("coverageAmount", insuranceFee.multiply(BigDecimal.valueOf(10)));
            status.put("effectiveDate", order.getStartTime());
            status.put("expiryDate", order.getEndTime());
        }

        log.info("查询保险状态，orderId={}, purchased={}", orderId, order.getInsurancePurchased());

        return status;
    }

    @Override
    public boolean isInsurancePurchased(Long orderId) {
        BoardingOrder order = orderMapper.selectById(orderId);
        return order != null && order.getInsurancePurchased() == 1;
    }
}
