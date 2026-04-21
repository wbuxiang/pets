package com.qijun.petboard.petsystem.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 智能预约调度服务接口
 */
public interface ScheduleService {

    /**
     * 检查笼舍在指定时间段是否可用
     *
     * @param cageId    笼舍ID
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 是否可用
     */
    boolean checkCageAvailability(Long cageId, LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 智能推荐可用笼舍
     *
     * @param merchantId 商家ID
     * @param petType    宠物类型：1-猫，2-狗
     * @param startTime  开始时间
     * @param endTime    结束时间
     * @return 可用笼舍列表（按优先级排序）
     */
    List<Map<String, Object>> recommendCages(Long merchantId, Integer petType, LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 为订单自动分配笼舍
     *
     * @param orderId    订单ID
     * @param merchantId 商家ID
     * @param petType    宠物类型
     * @param startTime  开始时间
     * @param endTime    结束时间
     * @return 分配的笼舍ID
     */
    Long autoAssignCage(Long orderId, Long merchantId, Integer petType, LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 释放订单占用的笼舍
     *
     * @param orderId 订单ID
     */
    void releaseCage(Long orderId);

    /**
     * 获取笼舍占用情况（未来7天）
     *
     * @param cageId 笼舍ID
     * @return 占用情况时间轴
     */
    List<Map<String, Object>> getCageOccupancyTimeline(Long cageId);
}
