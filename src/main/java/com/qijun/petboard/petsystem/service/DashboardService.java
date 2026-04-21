package com.qijun.petboard.petsystem.service;

import java.util.Map;

/**
 * 管理员驾驶舱服务接口
 */
public interface DashboardService {

    /**
     * 获取全局统计数据
     */
    Map<String, Object> getGlobalStats();

    /**
     * 获取订单趋势数据
     */
    Map<String, Object> getOrderTrend(int days);

    /**
     * 获取收入统计
     */
    Map<String, Object> getRevenueStats(int days);

    /**
     * 获取商家排行
     */
    Map<String, Object> getMerchantRanking(int limit);

    /**
     * 获取异常预警数量
     */
    Long getAbnormalAlertCount();

    /**
     * 获取宠物健康状态分布
     */
    Map<String, Object> getPetHealthDistribution();
}
