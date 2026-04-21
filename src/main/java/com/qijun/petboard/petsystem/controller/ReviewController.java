package com.qijun.petboard.petsystem.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.qijun.petboard.petsystem.common.Result;
import com.qijun.petboard.petsystem.entity.BoardingOrder;
import com.qijun.petboard.petsystem.entity.Review;
import com.qijun.petboard.petsystem.service.BoardingOrderService;
import com.qijun.petboard.petsystem.service.ReviewService;
import com.qijun.petboard.petsystem.util.JwtUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 用户端-多维度评价控制器
 */
@Tag(name = "用户端-评价系统")
@RestController
@RequestMapping("/api/review")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;
    private final BoardingOrderService orderService;
    private final JwtUtil jwtUtil;

    @Operation(summary = "创建多维度评价")
    @PostMapping
    public Result<Review> createReview(@RequestBody Review review, HttpServletRequest request) {
        Long userId = jwtUtil.getUserIdFromRequest(request);

        // 验证订单属于该用户且已完成
        BoardingOrder order = orderService.getOrderById(review.getOrderId());
        if (!order.getUserId().equals(userId)) {
            return Result.error("无权评价该订单");
        }
        if (order.getStatus() != 3) {
            return Result.error("只能评价已完成的订单");
        }

        review.setUserId(userId);
        review.setMerchantId(order.getMerchantId());

        return Result.ok(reviewService.createReview(review));
    }

    @Operation(summary = "查询订单的评价")
    @GetMapping("/order/{orderId}")
    public Result<Review> getReviewByOrderId(@PathVariable Long orderId) {
        return Result.ok(reviewService.getReviewByOrderId(orderId));
    }

    @Operation(summary = "查询商家的评价列表")
    @GetMapping("/merchant/{merchantId}")
    public Result<Page<Review>> getMerchantReviews(
            @PathVariable Long merchantId,
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "10") int size) {
        return Result.ok(reviewService.getMerchantReviews(merchantId, current, size));
    }

    @Operation(summary = "获取商家平均评分")
    @GetMapping("/merchant/{merchantId}/rating")
    public Result<Review> getMerchantRatingStats(@PathVariable Long merchantId) {
        return Result.ok(reviewService.getMerchantRatingStats(merchantId));
    }
}
