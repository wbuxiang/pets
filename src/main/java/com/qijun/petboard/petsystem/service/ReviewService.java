package com.qijun.petboard.petsystem.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.qijun.petboard.petsystem.entity.Review;

/**
 * 评价服务接口（多维度评价）
 */
public interface ReviewService {

    /**
     * 创建多维度评价
     */
    Review createReview(Review review);

    /**
     * 查询订单的评价
     */
    Review getReviewByOrderId(Long orderId);

    /**
     * 查询商家的评价列表
     */
    Page<Review> getMerchantReviews(Long merchantId, int current, int size);

    /**
     * 计算商家平均评分
     */
    Review getMerchantRatingStats(Long merchantId);
}
