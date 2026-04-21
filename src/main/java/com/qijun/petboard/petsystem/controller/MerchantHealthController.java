package com.qijun.petboard.petsystem.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.qijun.petboard.petsystem.common.Result;
import com.qijun.petboard.petsystem.entity.BoardingOrder;
import com.qijun.petboard.petsystem.entity.HealthCheckLog;
import com.qijun.petboard.petsystem.entity.Merchant;
import com.qijun.petboard.petsystem.mapper.MerchantMapper;
import com.qijun.petboard.petsystem.service.BoardingOrderService;
import com.qijun.petboard.petsystem.service.HealthCheckLogService;
import com.qijun.petboard.petsystem.util.JwtUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 商家端-健康检测控制器
 */
@Tag(name = "商家端-健康检测")
@RestController
@RequestMapping("/api/merchant/health")
@RequiredArgsConstructor
public class MerchantHealthController {

    private final HealthCheckLogService healthCheckLogService;
    private final BoardingOrderService orderService;
    private final JwtUtil jwtUtil;
    private final MerchantMapper merchantMapper;

    @Operation(summary = "创建健康检测记录")
    @PostMapping
    public Result<HealthCheckLog> createHealthCheck(@RequestBody HealthCheckLog healthLog, HttpServletRequest request) {
        // 验证订单是否属于该商家
        BoardingOrder order = orderService.getOrderById(healthLog.getOrderId());
        Long userId = jwtUtil.getUserIdFromRequest(request);
        if (!order.getMerchantId().equals(getMerchantIdByUserId(userId))) {
            return Result.error("无权操作该订单");
        }
        return Result.ok(healthCheckLogService.createHealthCheck(healthLog));
    }

    @Operation(summary = "查询订单的健康检测记录")
    @GetMapping("/order/{orderId}")
    public Result<List<HealthCheckLog>> getOrderHealthChecks(@PathVariable Long orderId) {
        return Result.ok(healthCheckLogService.getOrderHealthChecks(orderId));
    }

    @Operation(summary = "查询异常检测记录")
    @GetMapping("/order/{orderId}/abnormal")
    public Result<List<HealthCheckLog>> getAbnormalChecks(@PathVariable Long orderId) {
        return Result.ok(healthCheckLogService.getAbnormalChecks(orderId));
    }

    @Operation(summary = "查询健康检测详情")
    @GetMapping("/{logId}")
    public Result<HealthCheckLog> getHealthCheckById(@PathVariable Long logId) {
        return Result.ok(healthCheckLogService.getHealthCheckById(logId));
    }

    private Long getMerchantIdByUserId(Long userId) {
        LambdaQueryWrapper<Merchant> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Merchant::getUserId, userId);
        Merchant merchant = merchantMapper.selectOne(wrapper);
        if (merchant == null) {
            throw new RuntimeException("商家信息不存在");
        }
        return merchant.getId();
    }
}
