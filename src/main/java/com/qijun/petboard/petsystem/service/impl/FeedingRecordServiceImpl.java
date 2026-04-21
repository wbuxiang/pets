package com.qijun.petboard.petsystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.qijun.petboard.petsystem.entity.BoardingOrder;
import com.qijun.petboard.petsystem.entity.FeedingRecord;
import com.qijun.petboard.petsystem.mapper.BoardingOrderMapper;
import com.qijun.petboard.petsystem.mapper.FeedingRecordMapper;
import com.qijun.petboard.petsystem.service.FeedingRecordService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 喂养记录服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FeedingRecordServiceImpl implements FeedingRecordService {

    private final FeedingRecordMapper feedingRecordMapper;
    private final BoardingOrderMapper orderMapper;

    @Override
    public FeedingRecord createFeedingRecord(FeedingRecord record) {
        // 验证订单是否存在且进行中
        BoardingOrder order = orderMapper.selectById(record.getOrderId());
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (order.getStatus() != 2) {
            throw new RuntimeException("只能为进行中的订单打卡");
        }

        record.setFeedTime(LocalDateTime.now());
        feedingRecordMapper.insert(record);
        log.info("创建喂养记录成功，recordId={}, orderId={}, mealType={}", record.getId(), record.getOrderId(), record.getMealType());
        return record;
    }

    @Override
    public List<FeedingRecord> getOrderFeedingRecords(Long orderId) {
        LambdaQueryWrapper<FeedingRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FeedingRecord::getOrderId, orderId)
                .orderByDesc(FeedingRecord::getFeedTime);
        return feedingRecordMapper.selectList(wrapper);
    }

    @Override
    public FeedingRecord getFeedingRecordById(Long recordId) {
        FeedingRecord record = feedingRecordMapper.selectById(recordId);
        if (record == null) {
            throw new RuntimeException("喂养记录不存在");
        }
        return record;
    }
}
