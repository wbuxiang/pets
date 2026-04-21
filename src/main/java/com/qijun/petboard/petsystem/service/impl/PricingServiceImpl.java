package com.qijun.petboard.petsystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.qijun.petboard.petsystem.entity.PricingRule;
import com.qijun.petboard.petsystem.mapper.PricingRuleMapper;
import com.qijun.petboard.petsystem.service.PricingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 动态定价服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PricingServiceImpl implements PricingService {

    private final PricingRuleMapper pricingRuleMapper;

    @Override
    public BigDecimal calculateFinalPrice(BigDecimal basePrice, LocalDateTime startTime, LocalDateTime endTime, BigDecimal extraServices) {
        // 计算天数
        long days = java.time.Duration.between(startTime, endTime).toDays();
        if (days <= 0) days = 1;

        // 基础总价
        BigDecimal totalBasePrice = basePrice.multiply(BigDecimal.valueOf(days));

        // 获取适用的定价规则
        List<PricingRule> applicableRules = getApplicableRules(startTime.toLocalDate(), endTime.toLocalDate(), days);

        // 应用规则
        BigDecimal finalPrice = totalBasePrice;
        for (PricingRule rule : applicableRules) {
            if (rule.getRuleType() == 1) {
                // 节假日溢价
                finalPrice = finalPrice.multiply(rule.getCoefficient());
                log.info("应用节假日溢价规则：{}，系数：{}", rule.getRuleName(), rule.getCoefficient());
            } else if (rule.getRuleType() == 2) {
                // 长期折扣
                finalPrice = finalPrice.multiply(rule.getCoefficient());
                log.info("应用长期折扣规则：{}，系数：{}", rule.getRuleName(), rule.getCoefficient());
            }
        }

        // 加上增值服务费用
        if (extraServices != null) {
            finalPrice = finalPrice.add(extraServices);
        }

        // 保留两位小数
        finalPrice = finalPrice.setScale(2, RoundingMode.HALF_UP);

        log.info("价格计算完成：基础价格={}, 天数={}, 增值服务={}, 最终价格={}",
                basePrice, days, extraServices, finalPrice);

        return finalPrice;
    }

    private List<PricingRule> getApplicableRules(LocalDate startDate, LocalDate endDate, long days) {
        List<PricingRule> applicableRules = new ArrayList<>();

        // 查询所有启用的规则
        LambdaQueryWrapper<PricingRule> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PricingRule::getStatus, 1);
        List<PricingRule> allRules = pricingRuleMapper.selectList(wrapper);

        for (PricingRule rule : allRules) {
            // 节假日规则：日期范围重叠
            if (rule.getRuleType() == 1) {
                if (rule.getStartDate() != null && rule.getEndDate() != null) {
                    if (!startDate.isAfter(rule.getEndDate()) && !endDate.isBefore(rule.getStartDate())) {
                        applicableRules.add(rule);
                    }
                }
            }
            // 长期折扣规则：根据天数
            else if (rule.getRuleType() == 2) {
                // 这里可以添加更复杂的天数判断逻辑
                applicableRules.add(rule);
            }
        }

        return applicableRules;
    }

    @Override
    public List<PricingRule> getActiveRules() {
        LambdaQueryWrapper<PricingRule> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PricingRule::getStatus, 1)
                .orderByAsc(PricingRule::getRuleType);
        return pricingRuleMapper.selectList(wrapper);
    }

    @Override
    public PricingRule addPricingRule(PricingRule rule) {
        rule.setStatus(1);
        pricingRuleMapper.insert(rule);
        log.info("添加定价规则成功，ruleId={}, ruleName={}", rule.getId(), rule.getRuleName());
        return rule;
    }

    @Override
    public PricingRule updatePricingRule(PricingRule rule) {
        PricingRule existing = pricingRuleMapper.selectById(rule.getId());
        if (existing == null) {
            throw new RuntimeException("定价规则不存在");
        }
        pricingRuleMapper.updateById(rule);
        log.info("更新定价规则成功，ruleId={}", rule.getId());
        return pricingRuleMapper.selectById(rule.getId());
    }

    @Override
    public void deletePricingRule(Long ruleId) {
        PricingRule rule = pricingRuleMapper.selectById(ruleId);
        if (rule == null) {
            throw new RuntimeException("定价规则不存在");
        }
        pricingRuleMapper.deleteById(ruleId);
        log.info("删除定价规则成功，ruleId={}", ruleId);
    }

    @Override
    public List<PricingRule> getAllRules() {
        return pricingRuleMapper.selectList(null);
    }
}
