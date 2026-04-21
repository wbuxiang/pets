package com.qijun.petboard.petsystem.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.qijun.petboard.petsystem.common.Result;
import com.qijun.petboard.petsystem.entity.Merchant;
import com.qijun.petboard.petsystem.service.MerchantAuditService;
import com.qijun.petboard.petsystem.util.JwtUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 商家资质审核控制器
 */
@Tag(name = "商家资质审核")
@RestController
@RequestMapping("/api/merchant/audit")
@RequiredArgsConstructor
public class MerchantAuditController {

    private final MerchantAuditService merchantAuditService;
    private final JwtUtil jwtUtil;

    @Operation(summary = "提交商家资质审核申请")
    @PostMapping("/submit")
    public Result<Merchant> submitAudit(@RequestBody Merchant merchant) {
        return Result.ok(merchantAuditService.submitAudit(merchant));
    }

    @Operation(summary = "查询商家审核状态")
    @GetMapping("/status")
    public Result<Merchant> getAuditStatus(HttpServletRequest request) {
        Long userId = jwtUtil.getUserIdFromRequest(request);
        // 查询该用户关联的商家
        Merchant merchant = merchantAuditService.getAuditStatus(userId);
        return Result.ok(merchant);
    }

    @Operation(summary = "管理员-查询待审核商家列表")
    @GetMapping("/pending")
    public Result<Page<Merchant>> getPendingAudits(
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "10") int size) {
        return Result.ok(merchantAuditService.getPendingAudits(current, size));
    }

    @Operation(summary = "管理员-查询所有商家审核列表")
    @GetMapping("/all")
    public Result<Page<Merchant>> getAllAudits(
            @RequestParam(required = false) Integer auditStatus,
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "10") int size) {
        return Result.ok(merchantAuditService.getAllAudits(auditStatus, current, size));
    }

    @Operation(summary = "管理员-审核商家资质")
    @PostMapping("/handle")
    public Result<Merchant> handleAudit(@RequestBody AuditRequest request) {
        Merchant merchant = merchantAuditService.auditMerchant(
                request.getMerchantId(),
                request.getAuditStatus(),
                request.getAuditRemark()
        );
        return Result.ok(merchant);
    }

    /**
     * 审核请求DTO
     */
    @lombok.Data
    public static class AuditRequest {
        private Long merchantId;
        private Integer auditStatus; // 1-通过，2-拒绝
        private String auditRemark;
    }
}
