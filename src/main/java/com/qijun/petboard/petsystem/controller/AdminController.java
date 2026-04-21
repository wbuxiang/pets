package com.qijun.petboard.petsystem.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.qijun.petboard.petsystem.common.Result;
import com.qijun.petboard.petsystem.entity.Merchant;
import com.qijun.petboard.petsystem.entity.User;
import com.qijun.petboard.petsystem.service.AdminService;
import com.qijun.petboard.petsystem.vo.DashboardVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * 管理员功能 Controller
 */
@Tag(name = "管理员功能", description = "用户管理、商家审核、数据看板接口")
@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    @Autowired
    private AdminService adminService;

    /**
     * 分页查询所有用户（支持按手机号/角色筛选）
     */
    @Operation(summary = "查询所有用户", description = "管理员分页查询用户列表，支持手机号模糊查询和角色筛选")
    @GetMapping("/users")
    public Result<IPage<User>> listUsers(
            @Parameter(description = "手机号（可选模糊查询）") @RequestParam(required = false) String phone,
            @Parameter(description = "角色筛选：0-普通用户，1-商家，2-管理员") @RequestParam(required = false) Integer role,
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") int pageNum,
            @Parameter(description = "每页条数") @RequestParam(defaultValue = "10") int pageSize) {
        IPage<User> page = adminService.listUsers(phone, role, pageNum, pageSize);
        return Result.success(page);
    }

    /**
     * 封禁/解封用户
     */
    @Operation(summary = "封禁/解封用户", description = "管理员更新用户状态：0-禁用，1-正常")
    @PutMapping("/user/status/{userId}")
    public Result<Void> toggleUserStatus(
            @Parameter(description = "用户ID") @PathVariable Long userId,
            @Parameter(description = "目标状态：0-禁用，1-正常") @RequestParam Integer status) {
        try {
            boolean success = adminService.toggleUserStatus(userId, status);
            return success ? Result.success() : Result.error("操作失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 查询待审核商家列表
     */
    @Operation(summary = "查询待审核商家", description = "管理员查询审核状态为待审核（auditStatus=0）的商家列表")
    @GetMapping("/merchants/pending")
    public Result<IPage<Merchant>> listPendingMerchants(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") int pageNum,
            @Parameter(description = "每页条数") @RequestParam(defaultValue = "10") int pageSize) {
        IPage<Merchant> page = adminService.listPendingMerchants(pageNum, pageSize);
        return Result.success(page);
    }

    /**
     * 审核商家（通过/驳回）
     */
    @Operation(summary = "审核商家", description = "管理员审核商家资质：1-通过，2-驳回")
    @PutMapping("/merchant/audit/{merchantId}")
    public Result<Void> auditMerchant(
            @Parameter(description = "商家ID") @PathVariable Long merchantId,
            @Parameter(description = "审核结果：1-通过，2-驳回") @RequestParam Integer auditStatus,
            @Parameter(description = "审核备注") @RequestParam(required = false) String auditRemark) {
        try {
            boolean success = adminService.auditMerchant(merchantId, auditStatus, auditRemark);
            return success ? Result.success() : Result.error("审核失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取数据看板统计信息
     */
    @Operation(summary = "数据看板", description = "管理员查看平台统计数据：用户总数、商家总数、订单总数、今日新增、近7天趋势")
    @GetMapping("/dashboard")
    public Result<DashboardVO> getDashboard() {
        DashboardVO dashboard = adminService.getDashboardStats();
        return Result.success(dashboard);
    }
}
