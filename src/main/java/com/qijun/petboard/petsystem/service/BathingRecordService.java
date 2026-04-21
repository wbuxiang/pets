package com.qijun.petboard.petsystem.service;

import com.qijun.petboard.petsystem.entity.BathingRecord;

import java.util.List;

/**
 * 增值服务记录服务接口
 */
public interface BathingRecordService {

    /**
     * 创建增值服务记录
     */
    BathingRecord createServiceRecord(BathingRecord record);

    /**
     * 查询订单的增值服务记录列表
     */
    List<BathingRecord> getOrderServiceRecords(Long orderId);

    /**
     * 查询增值服务记录详情
     */
    BathingRecord getServiceRecordById(Long recordId);
}
