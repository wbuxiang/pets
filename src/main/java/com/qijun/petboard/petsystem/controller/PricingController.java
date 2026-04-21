package com.qijun.petboard.petsystem.controller;

import com.qijun.petboard.petsystem.common.Result;
import com.qijun.petboard.petsystem.entity.PricingRule;
import com.qijun.petboard.petsystem.service.PricingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 定价服务控制器
 */
@Tag(name = "定价服务")
@RestController
@RequestMapping("/api/pricing")
@RequiredArgsConstructor
public class PricingController {

    private final PricingService pricingService;

    @Operation(summary = "计算订单价格")
    @PostMapping("/calculate")
    public Result<BigDecimal> calculatePrice(
            @RequestParam BigDecimal basePrice,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime,
            @RequestParam(defaultValue = "0") BigDecimal extraServices) {
        BigDecimal finalPrice = pricingService.calculateFinalPrice(basePrice, startTime, endTime, extraServices);
        return Result.ok(finalPrice);
    }

    @Operation(summary = "获取当前生效的定价规则")
    @GetMapping("/active")
    public Result<List<PricingRule>> getActiveRules() {
        return Result.ok(pricingService.getActiveRules());
    }

    @Operation(summary = "查询所有定价规则")
    @GetMapping("/all")
    public Result<List<PricingRule>> getAllRules() {
        return Result.ok(pricingService.getAllRules());
    }

    @Operation(summary = "添加定价规则（管理员）")
    @PostMapping("/rule")
    public Result<PricingRule> addPricingRule(@RequestBody PricingRule rule) {
        return Result.ok(pricingService.addPricingRule(rule));
    }

    @Operation(summary = "更新定价规则（管理员）")
    @PutMapping("/rule")
    public Result<PricingRule> updatePricingRule(@RequestBody PricingRule rule) {
        return Result.ok(pricingService.updatePricingRule(rule));
    }

    @Operation(summary = "删除定价规则（管理员）")
    @DeleteMapping("/rule/{ruleId}")
    public Result<Void> deletePricingRule(@PathVariable Long ruleId) {
        pricingService.deletePricingRule(ruleId);
        return Result.ok();
    }
}
