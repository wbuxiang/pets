package com.qijun.petboard.petsystem.service;

import com.qijun.petboard.petsystem.entity.PricingRule;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 动态定价服务接口 (重构版 - 防篡改 & 精准计费)
 */
public interface PricingService {

    /**
     * 动态定价核心引擎：计算订单最终价格 (后端安全查库，防前端篡改)
     *
     * @param cageId          选择的笼舍ID
     * @param startDate       寄养开始日期
     * @param endDate         寄养结束日期
     * @param extraServiceIds 增值服务ID列表 (如洗澡、每日遛玩)
     * @param hasInsurance    是否购买宠物意外险
     * @return 最终计算的订单总价
     */
    BigDecimal calculateOrderPrice(Long cageId, LocalDate startDate, LocalDate endDate, List<Long> extraServiceIds, boolean hasInsurance);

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