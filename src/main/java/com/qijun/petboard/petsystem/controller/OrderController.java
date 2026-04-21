package com.qijun.petboard.petsystem.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.qijun.petboard.petsystem.common.Result;
import com.qijun.petboard.petsystem.entity.BoardingOrder;
import com.qijun.petboard.petsystem.service.BoardingOrderService;
import com.qijun.petboard.petsystem.util.JwtUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 用户端订单管理控制器
 */
@Tag(name = "用户端-订单管理")
@RestController
@RequestMapping("/api/order")
@RequiredArgsConstructor
public class OrderController {

    private final BoardingOrderService orderService;
    private final JwtUtil jwtUtil;

    @Operation(summary = "创建寄养订单")
    @PostMapping
    public Result<BoardingOrder> createOrder(@RequestBody BoardingOrder order, HttpServletRequest request) {
        Long userId = jwtUtil.getUserIdFromRequest(request);
        order.setUserId(userId);
        return Result.ok(orderService.createOrder(order));
    }

    @Operation(summary = "查询订单详情")
    @GetMapping("/{orderId}")
    public Result<BoardingOrder> getOrderById(@PathVariable Long orderId) {
        return Result.ok(orderService.getOrderById(orderId));
    }

    @Operation(summary = "分页查询我的订单")
    @GetMapping("/my")
    public Result<Page<BoardingOrder>> getMyOrders(
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Integer status,
            HttpServletRequest request) {
        Long userId = jwtUtil.getUserIdFromRequest(request);
        return Result.ok(orderService.getMyOrders(userId, current, size, status));
    }

    @Operation(summary = "取消订单")
    @PutMapping("/{orderId}/cancel")
    public Result<Void> cancelOrder(@PathVariable Long orderId, HttpServletRequest request) {
        Long userId = jwtUtil.getUserIdFromRequest(request);
        orderService.cancelOrder(orderId, userId);
        return Result.ok();
    }

    @Operation(summary = "完成订单")
    @PutMapping("/{orderId}/complete")
    public Result<Void> completeOrder(@PathVariable Long orderId, HttpServletRequest request) {
        Long userId = jwtUtil.getUserIdFromRequest(request);
        orderService.completeOrder(orderId, userId);
        return Result.ok();
    }
}
