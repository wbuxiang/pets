package com.qijun.petboard.petsystem.controller;

import com.qijun.petboard.petsystem.common.Result;
import com.qijun.petboard.petsystem.service.PaymentService;
import com.qijun.petboard.petsystem.util.JwtUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

/**
 * 支付与结算控制器
 */
@Tag(name = "支付与结算")
@RestController
@RequestMapping("/api/payment")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;
    private final JwtUtil jwtUtil;

    @Operation(summary = "创建支付订单")
    @PostMapping("/create/{orderId}")
    public Result<Map<String, Object>> createPayment(
            @PathVariable Long orderId,
            HttpServletRequest request) {
        Long userId = jwtUtil.getUserIdFromRequest(request);
        return Result.ok(paymentService.createPayment(orderId, userId));
    }

    @Operation(summary = "模拟支付回调（测试用）")
    @PostMapping("/callback/{paymentNo}")
    public Result<Map<String, Object>> simulatePaymentCallback(
            @PathVariable String paymentNo,
            @RequestParam(defaultValue = "true") boolean success) {
        return Result.ok(paymentService.simulatePaymentCallback(paymentNo, success));
    }

    @Operation(summary = "查询支付状态")
    @GetMapping("/status/{paymentNo}")
    public Result<Map<String, Object>> getPaymentStatus(@PathVariable String paymentNo) {
        return Result.ok(paymentService.getPaymentStatus(paymentNo));
    }

    @Operation(summary = "申请退款")
    @PostMapping("/refund/{orderId}")
    public Result<Map<String, Object>> applyRefund(
            @PathVariable Long orderId,
            @RequestParam String reason,
            HttpServletRequest request) {
        Long userId = jwtUtil.getUserIdFromRequest(request);
        return Result.ok(paymentService.applyRefund(orderId, userId, reason));
    }

    @Operation(summary = "处理退款（管理员）")
    @PostMapping("/refund/process/{refundNo}")
    public Result<Map<String, Object>> processRefund(
            @PathVariable String refundNo,
            @RequestParam boolean approved) {
        return Result.ok(paymentService.processRefund(refundNo, approved));
    }

    @Operation(summary = "结算额外费用")
    @PostMapping("/extra-charge/{orderId}")
    public Result<Map<String, Object>> settleExtraCharge(
            @PathVariable Long orderId,
            @RequestParam BigDecimal amount,
            @RequestParam String reason) {
        return Result.ok(paymentService.settleExtraCharge(orderId, amount, reason));
    }
}
