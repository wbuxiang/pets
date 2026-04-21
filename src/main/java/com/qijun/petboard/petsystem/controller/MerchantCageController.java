package com.qijun.petboard.petsystem.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.qijun.petboard.petsystem.common.Result;
import com.qijun.petboard.petsystem.entity.Cage;
import com.qijun.petboard.petsystem.entity.Merchant;
import com.qijun.petboard.petsystem.mapper.MerchantMapper;
import com.qijun.petboard.petsystem.service.CageService;
import com.qijun.petboard.petsystem.util.JwtUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 商家端-笼舍管理控制器
 */
@Tag(name = "商家端-笼舍管理")
@RestController
@RequestMapping("/api/merchant/cage")
@RequiredArgsConstructor
public class MerchantCageController {

    private final CageService cageService;
    private final JwtUtil jwtUtil;
    private final MerchantMapper merchantMapper;

    @Operation(summary = "添加笼舍配置")
    @PostMapping
    public Result<Cage> addCage(@RequestBody Cage cage, HttpServletRequest request) {
        Long userId = jwtUtil.getUserIdFromRequest(request);
        Merchant merchant = getMerchantByUserId(userId);
        cage.setMerchantId(merchant.getId());
        return Result.ok(cageService.addCage(cage));
    }

    @Operation(summary = "更新笼舍配置")
    @PutMapping
    public Result<Cage> updateCage(@RequestBody Cage cage, HttpServletRequest request) {
        Long userId = jwtUtil.getUserIdFromRequest(request);
        Merchant merchant = getMerchantByUserId(userId);
        // 验证笼舍属于该商家
        Cage existing = cageService.getCageById(cage.getId());
        if (!existing.getMerchantId().equals(merchant.getId())) {
            return Result.error("无权操作该笼舍");
        }
        return Result.ok(cageService.updateCage(cage));
    }

    @Operation(summary = "删除笼舍")
    @DeleteMapping("/{cageId}")
    public Result<Void> deleteCage(@PathVariable Long cageId, HttpServletRequest request) {
        Long userId = jwtUtil.getUserIdFromRequest(request);
        Merchant merchant = getMerchantByUserId(userId);
        Cage existing = cageService.getCageById(cageId);
        if (!existing.getMerchantId().equals(merchant.getId())) {
            return Result.error("无权操作该笼舍");
        }
        cageService.deleteCage(cageId);
        return Result.ok();
    }

    @Operation(summary = "查询笼舍详情")
    @GetMapping("/{cageId}")
    public Result<Cage> getCageById(@PathVariable Long cageId) {
        return Result.ok(cageService.getCageById(cageId));
    }

    @Operation(summary = "分页查询我的笼舍列表")
    @GetMapping("/list")
    public Result<Page<Cage>> getMyCages(
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "10") int size,
            HttpServletRequest request) {
        Long userId = jwtUtil.getUserIdFromRequest(request);
        Merchant merchant = getMerchantByUserId(userId);
        return Result.ok(cageService.getMerchantCages(merchant.getId(), current, size));
    }

    private Merchant getMerchantByUserId(Long userId) {
        Merchant merchant = merchantMapper.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Merchant>()
                        .eq(Merchant::getUserId, userId)
        );
        if (merchant == null) {
            throw new RuntimeException("商家信息不存在");
        }
        return merchant;
    }
}
