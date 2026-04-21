package com.qijun.petboard.petsystem.service;

import com.qijun.petboard.petsystem.entity.PricingRule;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 动态定价服务接口
 */
public interface PricingService {

    /**
     * 计算订单最终价格
     *
     * @param basePrice     基础价格
     * @param startTime     开始时间
     * @param endTime       结束时间
     * @param extraServices 增值服务费用
     * @return 最终价格
     */
    BigDecimal calculateFinalPrice(BigDecimal basePrice, LocalDateTime startTime, LocalDateTime endTime, BigDecimal extraServices);

    /**
     * 获取当前生效的定价规则
     */
    List<PricingRule> getActiveRules();

    /**
     * 添加定价规则（管理员）
     */
    PricingRule addPricingRule(PricingRule rule);

    /**
     * 更新定价规则
     */
    PricingRule updatePricingRule(PricingRule rule);

    /**
     * 删除定价规则
     */
    void deletePricingRule(Long ruleId);

    /**
     * 查询所有定价规则
     */
    List<PricingRule> getAllRules();
}
