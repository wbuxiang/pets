package com.qijun.petboard.petsystem.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.qijun.petboard.petsystem.common.Result;
import com.qijun.petboard.petsystem.service.AdminInterventionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

/**
 * 管理员深度介入工具控制器
 */
@Tag(name = "管理员端-深度介入工具")
@RestController
@RequestMapping("/api/admin/intervention")
@RequiredArgsConstructor
public class AdminInterventionController {

    private final AdminInterventionService adminInterventionService;

    @Operation(summary = "下发整改通知")
    @PostMapping("/rectification")
    public Result<Map<String, Object>> issueRectificationNotice(
            @RequestParam Long merchantId,
            @RequestParam String reason,
            @RequestParam String deadline) {
        return Result.ok(adminInterventionService.issueRectificationNotice(merchantId, reason, deadline));
    }

    @Operation(summary = "暂停商家服务")
    @PostMapping("/suspend/{merchantId}")
    public Result<Map<String, Object>> suspendMerchant(
            @PathVariable Long merchantId,
            @RequestParam String reason) {
        return Result.ok(adminInterventionService.suspendMerchant(merchantId, reason));
    }

    @Operation(summary = "恢复商家服务")
    @PostMapping("/resume/{merchantId}")
    public Result<Map<String, Object>> resumeMerchant(@PathVariable Long merchantId) {
        return Result.ok(adminInterventionService.resumeMerchant(merchantId));
    }

    @Operation(summary = "协调送医记录")
    @PostMapping("/medical-treatment")
    public Result<Map<String, Object>> coordinateMedicalTreatment(
            @RequestParam Long orderId,
            @RequestParam String hospitalName,
            @RequestParam String medicalRecord,
            @RequestParam BigDecimal cost) {
        return Result.ok(adminInterventionService.coordinateMedicalTreatment(
                orderId, hospitalName, medicalRecord, cost));
    }

    @Operation(summary = "查询商家违规记录")
    @GetMapping("/violations/{merchantId}")
    public Result<Page<Map<String, Object>>> getMerchantViolationRecords(
            @PathVariable Long merchantId,
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "10") int size) {
        return Result.ok(adminInterventionService.getMerchantViolationRecords(merchantId, current, size));
    }
}
