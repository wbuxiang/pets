package com.qijun.petboard.petsystem.controller;

import com.qijun.petboard.petsystem.common.Result;
import com.qijun.petboard.petsystem.entity.BathingRecord;
import com.qijun.petboard.petsystem.entity.BoardingOrder;
import com.qijun.petboard.petsystem.service.BathingRecordService;
import com.qijun.petboard.petsystem.service.BoardingOrderService;
import com.qijun.petboard.petsystem.util.JwtUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 商家端-增值服务记录控制器
 */
@Tag(name = "商家端-增值服务")
@RestController
@RequestMapping("/api/merchant/service")
@RequiredArgsConstructor
public class MerchantServiceController {

    private final BathingRecordService bathingRecordService;
    private final BoardingOrderService orderService;
    private final JwtUtil jwtUtil;

    @Operation(summary = "创建增值服务记录")
    @PostMapping
    public Result<BathingRecord> createServiceRecord(@RequestBody BathingRecord record, HttpServletRequest request) {
        BoardingOrder order = orderService.getOrderById(record.getOrderId());
        Long userId = jwtUtil.getUserIdFromRequest(request);
        if (!order.getMerchantId().equals(getMerchantIdByUserId(userId))) {
            return Result.error("无权操作该订单");
        }
        return Result.ok(bathingRecordService.createServiceRecord(record));
    }

    @Operation(summary = "查询订单的增值服务记录")
    @GetMapping("/order/{orderId}")
    public Result<List<BathingRecord>> getOrderServiceRecords(@PathVariable Long orderId) {
        return Result.ok(bathingRecordService.getOrderServiceRecords(orderId));
    }

    @Operation(summary = "查询增值服务记录详情")
    @GetMapping("/{recordId}")
    public Result<BathingRecord> getServiceRecordById(@PathVariable Long recordId) {
        return Result.ok(bathingRecordService.getServiceRecordById(recordId));
    }

    private Long getMerchantIdByUserId(Long userId) {
        return userId;
    }
}
