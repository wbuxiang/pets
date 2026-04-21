package com.qijun.petboard.petsystem.controller;

import com.qijun.petboard.petsystem.common.Result;
import com.qijun.petboard.petsystem.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 管理员端-全局驾驶舱控制器
 */
@Tag(name = "管理员端-全局驾驶舱")
@RestController
@RequestMapping("/api/admin/dashboard")
@RequiredArgsConstructor
public class AdminDashboardController {

    private final DashboardService dashboardService;

    @Operation(summary = "获取全局统计数据")
    @GetMapping("/stats")
    public Result<Map<String, Object>> getGlobalStats() {
        return Result.ok(dashboardService.getGlobalStats());
    }

    @Operation(summary = "获取订单趋势数据")
    @GetMapping("/order-trend")
    public Result<Map<String, Object>> getOrderTrend(@RequestParam(defaultValue = "30") int days) {
        return Result.ok(dashboardService.getOrderTrend(days));
    }

    @Operation(summary = "获取收入统计")
    @GetMapping("/revenue-stats")
    public Result<Map<String, Object>> getRevenueStats(@RequestParam(defaultValue = "30") int days) {
        return Result.ok(dashboardService.getRevenueStats(days));
    }

    @Operation(summary = "获取商家排行")
    @GetMapping("/merchant-ranking")
    public Result<Map<String, Object>> getMerchantRanking(@RequestParam(defaultValue = "10") int limit) {
        return Result.ok(dashboardService.getMerchantRanking(limit));
    }

    @Operation(summary = "获取异常预警数量")
    @GetMapping("/abnormal-alerts")
    public Result<Long> getAbnormalAlerts() {
        return Result.ok(dashboardService.getAbnormalAlertCount());
    }

    @Operation(summary = "获取宠物健康状态分布（近7天）")
    @GetMapping("/pet-health-distribution")
    public Result<Map<String, Object>> getPetHealthDistribution() {
        return Result.ok(dashboardService.getPetHealthDistribution());
    }
}
