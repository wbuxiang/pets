package com.qijun.petboard.petsystem.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * 数据看板 VO（管理员统计面板）
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DashboardVO {

    /**
     * 用户总数
     */
    private Long userCount;

    /**
     * 商家总数
     */
    private Long merchantCount;

    /**
     * 订单总数
     */
    private Long orderCount;

    /**
     * 今日新增订单数
     */
    private Long todayNewOrders;

    /**
     * 近7天订单趋势（日期 → 订单数）
     */
    private List<Map<String, Object>> orderTrend7Days;
}
