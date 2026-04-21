package com.qijun.petboard.petsystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.qijun.petboard.petsystem.entity.Review;
import com.qijun.petboard.petsystem.mapper.ReviewMapper;
import com.qijun.petboard.petsystem.service.ReviewService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 评价服务实现（多维度评价）
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ReviewServiceImpl implements ReviewService {

    private final ReviewMapper reviewMapper;

    @Override
    public Review createReview(Review review) {
        // 检查是否已评价
        LambdaQueryWrapper<Review> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Review::getOrderId, review.getOrderId());
        Review existing = reviewMapper.selectOne(wrapper);
        if (existing != null) {
            throw new RuntimeException("该订单已评价");
        }

        review.setCreateTime(LocalDateTime.now());
        reviewMapper.insert(review);

        log.info("创建多维度评价成功，reviewId={}, orderId={}, overallRating={}",
                review.getId(), review.getOrderId(), review.getOverallRating());

        return review;
    }

    @Override
    public Review getReviewByOrderId(Long orderId) {
        LambdaQueryWrapper<Review> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Review::getOrderId, orderId);
        return reviewMapper.selectOne(wrapper);
    }

    @Override
    public Page<Review> getMerchantReviews(Long merchantId, int current, int size) {
        Page<Review> page = new Page<>(current, size);
        LambdaQueryWrapper<Review> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Review::getMerchantId, merchantId)
                .orderByDesc(Review::getCreateTime);
        return reviewMapper.selectPage(page, wrapper);
    }

    @Override
    public Review getMerchantRatingStats(Long merchantId) {
        // 查询该商家的所有评价
        LambdaQueryWrapper<Review> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Review::getMerchantId, merchantId);
        List<Review> reviews = reviewMapper.selectList(wrapper);

        if (reviews.isEmpty()) {
            return null;
        }

        // 计算平均分
        double avgOverall = reviews.stream().mapToInt(Review::getOverallRating).average().orElse(0);
        double avgService = reviews.stream().mapToInt(Review::getServiceAttitude).average().orElse(0);
        double avgHygiene = reviews.stream().mapToInt(Review::getEnvironmentHygiene).average().orElse(0);
        double avgPetStatus = reviews.stream().mapToInt(Review::getPetStatus).average().orElse(0);

        Review stats = new Review();
        stats.setOverallRating((int) Math.round(avgOverall));
        stats.setServiceAttitude((int) Math.round(avgService));
        stats.setEnvironmentHygiene((int) Math.round(avgHygiene));
        stats.setPetStatus((int) Math.round(avgPetStatus));

        log.info("商家评分统计：merchantId={}, 综合={}, 服务={}, 卫生={}, 状态={}",
                merchantId, avgOverall, avgService, avgHygiene, avgPetStatus);

        return stats;
    }
}
