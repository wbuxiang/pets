package com.qijun.petboard.petsystem.service;

import com.qijun.petboard.petsystem.entity.FeedingRecord;

import java.util.List;

/**
 * 喂养记录服务接口
 */
public interface FeedingRecordService {

    /**
     * 创建喂养记录
     */
    FeedingRecord createFeedingRecord(FeedingRecord record);

    /**
     * 查询订单的喂养记录列表
     */
    List<FeedingRecord> getOrderFeedingRecords(Long orderId);

    /**
     * 查询喂养记录详情
     */
    FeedingRecord getFeedingRecordById(Long recordId);
}
