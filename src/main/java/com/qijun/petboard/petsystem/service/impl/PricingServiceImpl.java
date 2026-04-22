package com.qijun.petboard.petsystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.qijun.petboard.petsystem.entity.Cage;
import com.qijun.petboard.petsystem.entity.PricingRule;
import com.qijun.petboard.petsystem.entity.ServiceItem;
import com.qijun.petboard.petsystem.mapper.CageMapper;
import com.qijun.petboard.petsystem.mapper.PricingRuleMapper;
import com.qijun.petboard.petsystem.mapper.ServiceItemMapper;
import com.qijun.petboard.petsystem.service.PricingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
@Service
@RequiredArgsConstructor
public class PricingServiceImpl implements PricingService {

    private static final Pattern DAYS_PATTERN = Pattern.compile("(\\d+)\\s*天");

    private final PricingRuleMapper pricingRuleMapper;
    private final CageMapper cageMapper;
    private final ServiceItemMapper serviceItemMapper;

    @Override
    public BigDecimal calculateOrderPrice(
            Long cageId,
            LocalDate startDate,
            LocalDate endDate,
            List<Long> extraServiceIds,
            boolean hasInsurance) {

        if (cageId == null || startDate == null || endDate == null) {
            throw new RuntimeException("参数不完整");
        }
        if (endDate.isBefore(startDate)) {
            throw new RuntimeException("结束日期不能早于开始日期");
        }

        long days = ChronoUnit.DAYS.between(startDate, endDate);
        if (days <= 0) {
            days = 1;
        }

        Cage cage = cageMapper.selectById(cageId);
        if (cage == null) {
            throw new RuntimeException("所选笼舍不存在");
        }
        if (cage.getBasePrice() == null) {
            throw new RuntimeException("笼舍基础价格缺失");
        }

        BigDecimal totalBasePrice = cage.getBasePrice().multiply(BigDecimal.valueOf(days));
        BigDecimal adjustedBasePrice = applyRules(totalBasePrice, startDate, endDate, days);

        BigDecimal extraServicesTotal = BigDecimal.ZERO;
        if (extraServiceIds != null && !extraServiceIds.isEmpty()) {
            for (Long serviceId : extraServiceIds) {
                ServiceItem item = serviceItemMapper.selectById(serviceId);
                if (item != null && item.getPrice() != null && Integer.valueOf(1).equals(item.getStatus())) {
                    extraServicesTotal = extraServicesTotal.add(item.getPrice());
                }
            }
        }

        BigDecimal insuranceFee = hasInsurance ? new BigDecimal("25.00") : BigDecimal.ZERO;

        BigDecimal finalPrice = adjustedBasePrice
                .add(extraServicesTotal)
                .add(insuranceFee)
                .setScale(2, RoundingMode.HALF_UP);

        log.info("Price calculated, cageId={}, days={}, base={}, adjustedBase={}, extra={}, insurance={}, final={}",
                cageId, days, totalBasePrice, adjustedBasePrice, extraServicesTotal, insuranceFee, finalPrice);
        return finalPrice;
    }

    private BigDecimal applyRules(BigDecimal basePrice, LocalDate startDate, LocalDate endDate, long days) {
        BigDecimal price = basePrice;
        List<PricingRule> rules = getActiveRules();

        List<PricingRule> holidayRules = new ArrayList<>();
        List<PricingRule> durationRules = new ArrayList<>();

        for (PricingRule rule : rules) {
            if (rule.getRuleType() == null || rule.getCoefficient() == null) {
                continue;
            }
            if (rule.getRuleType() == 1 && isDateRuleApplicable(rule, startDate, endDate)) {
                holidayRules.add(rule);
            }
            if (rule.getRuleType() == 2 && isDurationRuleApplicable(rule, startDate, endDate, days)) {
                durationRules.add(rule);
            }
        }

        for (PricingRule rule : holidayRules) {
            price = price.multiply(rule.getCoefficient());
        }

        Optional<PricingRule> bestDurationRule = durationRules.stream()
                .min(Comparator.comparing(PricingRule::getCoefficient));
        if (bestDurationRule.isPresent()) {
            price = price.multiply(bestDurationRule.get().getCoefficient());
        }

        return price;
    }

    private boolean isDateRuleApplicable(PricingRule rule, LocalDate startDate, LocalDate endDate) {
        if (rule.getStartDate() == null || rule.getEndDate() == null) {
            return false;
        }
        return !startDate.isAfter(rule.getEndDate()) && !endDate.isBefore(rule.getStartDate());
    }

    private boolean isDurationRuleApplicable(PricingRule rule, LocalDate startDate, LocalDate endDate, long days) {
        if (rule.getStartDate() != null && rule.getEndDate() != null && !isDateRuleApplicable(rule, startDate, endDate)) {
            return false;
        }

        Integer minDays = extractMinDays(rule);
        if (minDays == null) {
            return true;
        }
        return days >= minDays;
    }

    private Integer extractMinDays(PricingRule rule) {
        String text = (rule.getRuleName() == null ? "" : rule.getRuleName()) + " "
                + (rule.getDescription() == null ? "" : rule.getDescription());
        Matcher matcher = DAYS_PATTERN.matcher(text);
        if (matcher.find()) {
            return Integer.parseInt(matcher.group(1));
        }
        return null;
    }

    @Override
    public List<PricingRule> getActiveRules() {
        LambdaQueryWrapper<PricingRule> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PricingRule::getStatus, 1)
                .orderByAsc(PricingRule::getRuleType)
                .orderByAsc(PricingRule::getId);
        return pricingRuleMapper.selectList(wrapper);
    }

    @Override
    public PricingRule addPricingRule(PricingRule rule) {
        rule.setStatus(1);
        pricingRuleMapper.insert(rule);
        return rule;
    }

    @Override
    public PricingRule updatePricingRule(PricingRule rule) {
        PricingRule existing = pricingRuleMapper.selectById(rule.getId());
        if (existing == null) {
            throw new RuntimeException("定价规则不存在");
        }
        pricingRuleMapper.updateById(rule);
        return pricingRuleMapper.selectById(rule.getId());
    }

    @Override
    public void deletePricingRule(Long ruleId) {
        PricingRule rule = pricingRuleMapper.selectById(ruleId);
        if (rule == null) {
            throw new RuntimeException("定价规则不存在");
        }
        pricingRuleMapper.deleteById(ruleId);
    }

    @Override
    public List<PricingRule> getAllRules() {
        LambdaQueryWrapper<PricingRule> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(PricingRule::getRuleType)
                .orderByAsc(PricingRule::getId);
        return pricingRuleMapper.selectList(wrapper);
    }
}
