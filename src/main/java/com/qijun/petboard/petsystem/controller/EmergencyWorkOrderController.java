package com.qijun.petboard.petsystem.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.qijun.petboard.petsystem.common.Result;
import com.qijun.petboard.petsystem.entity.BoardingOrder;
import com.qijun.petboard.petsystem.entity.EmergencyWorkOrder;
import com.qijun.petboard.petsystem.service.BoardingOrderService;
import com.qijun.petboard.petsystem.service.EmergencyWorkOrderService;
import com.qijun.petboard.petsystem.util.JwtUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 应急工单控制器（用户/商家/管理员三端通用）
 */
@Tag(name = "应急工单")
@RestController
@RequestMapping("/api/workorder")
@RequiredArgsConstructor
public class EmergencyWorkOrderController {

    private final EmergencyWorkOrderService workOrderService;
    private final BoardingOrderService orderService;
    private final JwtUtil jwtUtil;

    @Operation(summary = "创建应急工单（用户申请退款/投诉）")
    @PostMapping
    public Result<EmergencyWorkOrder> createWorkOrder(@RequestBody EmergencyWorkOrder workOrder, HttpServletRequest request) {
        Long userId = jwtUtil.getUserIdFromRequest(request);
        workOrder.setUserId(userId);

        // 验证订单属于该用户
        BoardingOrder order = orderService.getOrderById(workOrder.getOrderId());
        if (!order.getUserId().equals(userId)) {
            return Result.error("无权操作该订单");
        }

        return Result.ok(workOrderService.createWorkOrder(workOrder));
    }

    @Operation(summary = "查询工单详情")
    @GetMapping("/{workOrderId}")
    public Result<EmergencyWorkOrder> getWorkOrderById(@PathVariable Long workOrderId) {
        return Result.ok(workOrderService.getWorkOrderById(workOrderId));
    }

    @Operation(summary = "查询我的工单列表")
    @GetMapping("/my")
    public Result<Page<EmergencyWorkOrder>> getMyWorkOrders(
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "10") int size,
            HttpServletRequest request) {
        Long userId = jwtUtil.getUserIdFromRequest(request);
        return Result.ok(workOrderService.getUserWorkOrders(userId, 1, current, size));
    }

    @Operation(summary = "管理员-查询所有工单列表")
    @GetMapping("/admin/all")
    public Result<Page<EmergencyWorkOrder>> getAllWorkOrders(
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Integer type,
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "10") int size) {
        return Result.ok(workOrderService.getAllWorkOrders(status, type, current, size));
    }

    @Operation(summary = "管理员-处理工单（同意/拒绝）")
    @PutMapping("/admin/handle")
    public Result<EmergencyWorkOrder> handleWorkOrder(
            @RequestParam Long workOrderId,
            @RequestParam Integer status,
            @RequestParam String handleResult) {
        return Result.ok(workOrderService.updateWorkOrderStatus(workOrderId, status, handleResult));
    }
}
