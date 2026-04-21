package com.qijun.petboard.petsystem.controller;

import com.qijun.petboard.petsystem.common.Result;
import com.qijun.petboard.petsystem.service.AgreementService;
import com.qijun.petboard.petsystem.service.InsuranceService;
import com.qijun.petboard.petsystem.util.JwtUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 协议与保险控制器
 */
@Tag(name = "协议与保险")
@RestController
@RequestMapping("/api/agreement")
@RequiredArgsConstructor
public class AgreementController {

    private final AgreementService agreementService;
    private final InsuranceService insuranceService;
    private final JwtUtil jwtUtil;

    @Operation(summary = "生成电子寄养协议")
    @GetMapping("/generate/{orderId}")
    public Result<String> generateAgreement(@PathVariable Long orderId) {
        return Result.ok(agreementService.generateAgreement(orderId));
    }

    @Operation(summary = "签署电子协议")
    @PostMapping("/sign/{orderId}")
    public Result<Void> signAgreement(
            @PathVariable Long orderId,
            @RequestParam String signature,
            HttpServletRequest request) {
        Long userId = jwtUtil.getUserIdFromRequest(request);
        agreementService.signAgreement(orderId, userId, signature);
        return Result.ok();
    }

    @Operation(summary = "查询协议签署状态")
    @GetMapping("/status/{orderId}")
    public Result<Map<String, Object>> getAgreementStatus(@PathVariable Long orderId) {
        return Result.ok(agreementService.getAgreementStatus(orderId));
    }

    @Operation(summary = "购买宠物意外险")
    @PostMapping("/insurance/{orderId}")
    public Result<Map<String, Object>> purchaseInsurance(
            @PathVariable Long orderId,
            HttpServletRequest request) {
        Long userId = jwtUtil.getUserIdFromRequest(request);
        return Result.ok(insuranceService.purchaseInsurance(orderId, userId));
    }

    @Operation(summary = "查询保险状态")
    @GetMapping("/insurance/{orderId}")
    public Result<Map<String, Object>> getInsuranceStatus(@PathVariable Long orderId) {
        return Result.ok(insuranceService.getInsuranceStatus(orderId));
    }

    @Operation(summary = "计算保险费用")
    @GetMapping("/insurance/calculate")
    public Result<java.math.BigDecimal> calculateInsuranceFee(@RequestParam java.math.BigDecimal orderAmount) {
        return Result.ok(insuranceService.calculateInsuranceFee(orderAmount));
    }
}
