package com.qijun.petboard.petsystem.controller;

import com.qijun.petboard.petsystem.common.Result;
import com.qijun.petboard.petsystem.entity.ServiceItem;
import com.qijun.petboard.petsystem.service.ServiceItemService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 服务项目管理 Controller
 */
@Tag(name = "商家服务管理", description = "商家服务项目的增删改查接口")
@RestController
@RequestMapping("/api/service")
public class ServiceItemController {

    @Autowired
    private ServiceItemService serviceItemService;

    /**
     * 商家添加服务项目（需要商家或管理员角色）
     */
    @Operation(summary = "添加服务项目", description = "商家添加新的服务项目（寄养/接送/美容）")
    @PostMapping("/add")
    @PreAuthorize("hasAnyRole('MERCHANT', 'ADMIN')")
    public Result<ServiceItem> addService(@RequestBody ServiceItem serviceItem, Authentication authentication) {
        try {
            // 从 JWT 中获取当前登录用户 ID，设置为 merchantId 关联
            Long userId = (Long) authentication.getPrincipal();
            serviceItem.setMerchantId(userId);
            ServiceItem result = serviceItemService.addService(serviceItem);
            return Result.success("添加服务成功", result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 商家修改服务项目（需要商家或管理员角色）
     */
    @Operation(summary = "修改服务项目", description = "商家修改已有的服务项目信息")
    @PutMapping("/update")
    @PreAuthorize("hasAnyRole('MERCHANT', 'ADMIN')")
    public Result<Void> updateService(@RequestBody ServiceItem serviceItem, Authentication authentication) {
        try {
            Long userId = (Long) authentication.getPrincipal();
            serviceItem.setMerchantId(userId);
            boolean success = serviceItemService.updateService(serviceItem);
            return success ? Result.success() : Result.error("修改失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 商家删除服务项目（需要商家或管理员角色）
     */
    @Operation(summary = "删除服务项目", description = "商家删除指定的服务项目")
    @DeleteMapping("/delete/{id}")
    @PreAuthorize("hasAnyRole('MERCHANT', 'ADMIN')")
    public Result<Void> deleteService(
            @Parameter(description = "服务项目ID") @PathVariable Long id,
            Authentication authentication) {
        try {
            Long userId = (Long) authentication.getPrincipal();
            boolean success = serviceItemService.deleteService(id, userId);
            return success ? Result.success() : Result.error("删除失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 商家上架/下架服务（需要商家或管理员角色）
     */
    @Operation(summary = "上架/下架服务", description = "商家切换服务项目的上架/下架状态")
    @PutMapping("/toggle/{id}")
    @PreAuthorize("hasAnyRole('MERCHANT', 'ADMIN')")
    public Result<Void> toggleStatus(
            @Parameter(description = "服务项目ID") @PathVariable Long id,
            @Parameter(description = "状态：0-下架，1-上架") @RequestParam Integer status,
            Authentication authentication) {
        try {
            Long userId = (Long) authentication.getPrincipal();
            boolean success = serviceItemService.toggleStatus(id, status, userId);
            return success ? Result.success() : Result.error("操作失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 查询某商家的服务列表（公开接口，供用户端展示，仅上架服务）
     */
    @Operation(summary = "查询商家服务列表（公开）", description = "根据商家ID查询已上架的服务项目列表")
    @GetMapping("/merchant/{merchantId}")
    public Result<List<ServiceItem>> listByMerchantId(
            @Parameter(description = "商家ID") @PathVariable Long merchantId) {
        List<ServiceItem> list = serviceItemService.listByMerchantId(merchantId);
        return Result.success(list);
    }

    /**
     * 商家查询自己的全部服务（含上架和下架，需要商家角色）
     */
    @Operation(summary = "查询商家全部服务（管理端）", description = "商家查询自己的全部服务项目（含下架状态）")
    @GetMapping("/my")
    @PreAuthorize("hasAnyRole('MERCHANT', 'ADMIN')")
    public Result<List<ServiceItem>> listMyServices(Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        List<ServiceItem> list = serviceItemService.listAllByMerchantId(userId);
        return Result.success(list);
    }
}
