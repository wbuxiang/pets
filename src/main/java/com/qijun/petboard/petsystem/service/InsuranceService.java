package com.qijun.petboard.petsystem.service;

import java.math.BigDecimal;
import java.util.Map;

/**
 * 宠物保险服务接口
 */
public interface InsuranceService {

    /**
     * 购买宠物意外险
     *
     * @param orderId 订单ID
     * @param userId  用户ID
     * @return 保险信息
     */
    Map<String, Object> purchaseInsurance(Long orderId, Long userId);

    /**
     * 计算保险费用（订单金额的5%）
     *
     * @param orderAmount 订单金额
     * @return 保险费用
     */
    BigDecimal calculateInsuranceFee(BigDecimal orderAmount);

    /**
     * 查询保险状态
     *
     * @param orderId 订单ID
     * @return 保险信息
     */
    Map<String, Object> getInsuranceStatus(Long orderId);

    /**
     * 验证保险是否已购买
     *
     * @param orderId 订单ID
     * @return 是否已购买
     */
    boolean isInsurancePurchased(Long orderId);
}
