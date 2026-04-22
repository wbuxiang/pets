package com.qijun.petboard.petsystem.controller;

import com.qijun.petboard.petsystem.common.Result;
import com.qijun.petboard.petsystem.entity.BoardingOrder;
import com.qijun.petboard.petsystem.entity.FeedingRecord;
import com.qijun.petboard.petsystem.entity.Merchant;
import com.qijun.petboard.petsystem.mapper.MerchantMapper;
import com.qijun.petboard.petsystem.service.BoardingOrderService;
import com.qijun.petboard.petsystem.service.FeedingRecordService;
import com.qijun.petboard.petsystem.util.JwtUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

import java.util.List;

/**
 * 商家端-喂养打卡控制器
 */
@Tag(name = "商家端-喂养打卡")
@RestController
@RequestMapping("/api/merchant/feeding")
@RequiredArgsConstructor
public class MerchantFeedingController {

    private final FeedingRecordService feedingRecordService;
    private final BoardingOrderService orderService;
    private final JwtUtil jwtUtil;
    private final MerchantMapper merchantMapper;

    @Operation(summary = "创建喂养记录（打卡）")
    @PostMapping
    public Result<FeedingRecord> createFeedingRecord(@RequestBody FeedingRecord record, HttpServletRequest request) {
        // 验证订单是否属于该商家
        BoardingOrder order = orderService.getOrderById(record.getOrderId());
        Long userId = jwtUtil.getUserIdFromRequest(request);
        if (!order.getMerchantId().equals(getMerchantIdByUserId(userId))) {
            return Result.error("无权操作该订单");
        }
        return Result.ok(feedingRecordService.createFeedingRecord(record));
    }

    @Operation(summary = "查询订单的喂养记录")
    @GetMapping("/order/{orderId}")
    public Result<List<FeedingRecord>> getOrderFeedingRecords(@PathVariable Long orderId) {
        return Result.ok(feedingRecordService.getOrderFeedingRecords(orderId));
    }

    @Operation(summary = "查询喂养记录详情")
    @GetMapping("/{recordId}")
    public Result<FeedingRecord> getFeedingRecordById(@PathVariable Long recordId) {
        return Result.ok(feedingRecordService.getFeedingRecordById(recordId));
    }

    private Long getMerchantIdByUserId(Long userId) {
        LambdaQueryWrapper<Merchant> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Merchant::getUserId, userId);
        Merchant merchant = merchantMapper.selectOne(wrapper);
        if (merchant == null) {
            throw new RuntimeException("商家信息不存在");
        }
        return merchant.getId();
    }
}
