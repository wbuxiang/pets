package com.qijun.petboard.petsystem.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.qijun.petboard.petsystem.common.Result;
import com.qijun.petboard.petsystem.entity.Merchant;
import com.qijun.petboard.petsystem.entity.Review;
import com.qijun.petboard.petsystem.mapper.MerchantMapper;
import com.qijun.petboard.petsystem.service.ReviewService;
import com.qijun.petboard.petsystem.util.JwtUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 商家端评价管理控制器
 */
@Tag(name = "商家端-评价管理")
@RestController
@RequestMapping("/api/merchant/review")
@RequiredArgsConstructor
public class MerchantReviewController {

    private final ReviewService reviewService;
    private final JwtUtil jwtUtil;
    private final MerchantMapper merchantMapper;

    @Operation(summary = "分页查询商家评价列表")
    @GetMapping("/list")
    public Result<Page<Review>> getMerchantReviews(
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "10") int size,
            HttpServletRequest request) {
        Long userId = jwtUtil.getUserIdFromRequest(request);

        // 查询商家信息
        Merchant merchant = merchantMapper.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Merchant>()
                        .eq(Merchant::getUserId, userId)
        );
        if (merchant == null) {
            return Result.error("商家信息不存在");
        }

        return Result.ok(reviewService.getMerchantReviews(merchant.getId(), current, size));
    }

    // 注意：商家回复评价功能暂时移除，后续可通过工单系统实现
    
    /*
    @Operation(summary = "回复评价")
    @PutMapping("/reply")
    public Result<Void> replyReview(@RequestBody ReplyRequest request, HttpServletRequest httpRequest) {
        Long userId = jwtUtil.getUserIdFromRequest(httpRequest);
        
        // 查询商家信息
        Merchant merchant = merchantMapper.selectOne(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Merchant>()
                .eq(Merchant::getUserId, userId)
        );
        if (merchant == null) {
            return Result.error("商家信息不存在");
        }
        
        reviewService.replyReview(request.getReviewId(), merchant.getId(), request.getReply());
        return Result.ok();
    }
    */

    @Data
    public static class ReplyRequest {
        private Long reviewId;
        private String reply;
    }
}
