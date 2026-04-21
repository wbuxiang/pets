package com.qijun.petboard.petsystem.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.qijun.petboard.petsystem.common.Result;
import com.qijun.petboard.petsystem.entity.BoardingOrder;
import com.qijun.petboard.petsystem.entity.Merchant;
import com.qijun.petboard.petsystem.mapper.MerchantMapper;
import com.qijun.petboard.petsystem.service.BoardingOrderService;
import com.qijun.petboard.petsystem.util.JwtUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 商家端订单管理控制器
 */
@Tag(name = "商家端-订单管理")
@RestController
@RequestMapping("/api/merchant/order")
@RequiredArgsConstructor
public class MerchantOrderController {

    private final BoardingOrderService orderService;
    private final JwtUtil jwtUtil;
    private final MerchantMapper merchantMapper;

    @Operation(summary = "分页查询商家订单列表")
    @GetMapping("/list")
    public Result<Page<BoardingOrder>> getMerchantOrders(
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Integer status,
            HttpServletRequest request) {
        Long userId = jwtUtil.getUserIdFromRequest(request);

        // 查询商家信息
        LambdaQueryWrapper<Merchant> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Merchant::getUserId, userId);
        Merchant merchant = merchantMapper.selectOne(wrapper);
        if (merchant == null) {
            return Result.error("商家信息不存在");
        }

        // 查询该商家的订单
        return Result.ok(orderService.getMerchantOrders(merchant.getId(), current, size, status));
    }

    @Operation(summary = "接单")
    @PutMapping("/{orderId}/accept")
    public Result<Void> acceptOrder(@PathVariable Long orderId, HttpServletRequest request) {
        Long userId = jwtUtil.getUserIdFromRequest(request);

        LambdaQueryWrapper<Merchant> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Merchant::getUserId, userId);
        Merchant merchant = merchantMapper.selectOne(wrapper);
        if (merchant == null) {
            return Result.error("商家信息不存在");
        }

        orderService.acceptOrder(orderId, merchant.getId());
        return Result.ok();
    }

    @Operation(summary = "拒单")
    @PutMapping("/{orderId}/reject")
    public Result<Void> rejectOrder(@PathVariable Long orderId, HttpServletRequest request) {
        Long userId = jwtUtil.getUserIdFromRequest(request);

        LambdaQueryWrapper<Merchant> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Merchant::getUserId, userId);
        Merchant merchant = merchantMapper.selectOne(wrapper);
        if (merchant == null) {
            return Result.error("商家信息不存在");
        }

        orderService.rejectOrder(orderId, merchant.getId());
        return Result.ok();
    }

    @Operation(summary = "开始服务")
    @PutMapping("/{orderId}/start")
    public Result<Void> startService(@PathVariable Long orderId, HttpServletRequest request) {
        Long userId = jwtUtil.getUserIdFromRequest(request);

        LambdaQueryWrapper<Merchant> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Merchant::getUserId, userId);
        Merchant merchant = merchantMapper.selectOne(wrapper);
        if (merchant == null) {
            return Result.error("商家信息不存在");
        }

        orderService.startService(orderId, merchant.getId());
        return Result.ok();
    }
}
