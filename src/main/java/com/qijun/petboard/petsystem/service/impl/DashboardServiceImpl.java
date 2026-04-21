package com.qijun.petboard.petsystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.qijun.petboard.petsystem.entity.BoardingOrder;
import com.qijun.petboard.petsystem.entity.HealthCheckLog;
import com.qijun.petboard.petsystem.entity.Merchant;
import com.qijun.petboard.petsystem.mapper.BoardingOrderMapper;
import com.qijun.petboard.petsystem.mapper.HealthCheckLogMapper;
import com.qijun.petboard.petsystem.mapper.MerchantMapper;
import com.qijun.petboard.petsystem.mapper.UserMapper;
import com.qijun.petboard.petsystem.service.DashboardService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

/**
 * 管理员驾驶舱服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final BoardingOrderMapper orderMapper;
    private final MerchantMapper merchantMapper;
    private final UserMapper userMapper;
    private final HealthCheckLogMapper healthCheckLogMapper;

    @Override
    public Map<String, Object> getGlobalStats() {
        Map<String, Object> stats = new HashMap<>();

        // 总用户数
        Long totalUsers = userMapper.selectCount(null);
        stats.put("totalUsers", totalUsers);

        // 总商家数
        Long totalMerchants = merchantMapper.selectCount(null);
        stats.put("totalMerchants", totalMerchants);

        // 总订单数
        Long totalOrders = orderMapper.selectCount(null);
        stats.put("totalOrders", totalOrders);

        // 进行中订单数
        LambdaQueryWrapper<BoardingOrder> ongoingWrapper = new LambdaQueryWrapper<>();
        ongoingWrapper.eq(BoardingOrder::getStatus, 2);
        Long ongoingOrders = orderMapper.selectCount(ongoingWrapper);
        stats.put("ongoingOrders", ongoingOrders);

        // 总收入（已完成订单）
        LambdaQueryWrapper<BoardingOrder> completedWrapper = new LambdaQueryWrapper<>();
        completedWrapper.eq(BoardingOrder::getStatus, 3);
        List<BoardingOrder> completedOrders = orderMapper.selectList(completedWrapper);
        BigDecimal totalRevenue = completedOrders.stream()
                .map(BoardingOrder::getTotalAmount)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        stats.put("totalRevenue", totalRevenue);

        // 异常预警数
        Long abnormalCount = getAbnormalAlertCount();
        stats.put("abnormalAlerts", abnormalCount);

        log.info("获取全局统计数据成功");
        return stats;
    }

    @Override
    public Map<String, Object> getOrderTrend(int days) {
        Map<String, Object> trend = new HashMap<>();
        LocalDateTime now = LocalDateTime.now();
        List<String> dates = new ArrayList<>();
        List<Long> counts = new ArrayList<>();

        // 查询最近N天的订单数据
        for (int i = days - 1; i >= 0; i--) {
            LocalDateTime startOfDay = now.minusDays(i).toLocalDate().atStartOfDay();
            LocalDateTime endOfDay = startOfDay.plusDays(1);

            LambdaQueryWrapper<BoardingOrder> wrapper = new LambdaQueryWrapper<>();
            wrapper.ge(BoardingOrder::getCreateTime, startOfDay)
                    .lt(BoardingOrder::getCreateTime, endOfDay);

            Long count = orderMapper.selectCount(wrapper);
            dates.add(startOfDay.toLocalDate().toString());
            counts.add(count);
        }

        trend.put("dates", dates);
        trend.put("counts", counts);

        return trend;
    }

    @Override
    public Map<String, Object> getRevenueStats(int days) {
        Map<String, Object> stats = new HashMap<>();
        LocalDateTime now = LocalDateTime.now();
        List<String> dates = new ArrayList<>();
        List<BigDecimal> revenues = new ArrayList<>();

        // 查询最近N天的收入数据
        for (int i = days - 1; i >= 0; i--) {
            LocalDateTime startOfDay = now.minusDays(i).toLocalDate().atStartOfDay();
            LocalDateTime endOfDay = startOfDay.plusDays(1);

            LambdaQueryWrapper<BoardingOrder> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(BoardingOrder::getStatus, 3) // 已完成
                    .ge(BoardingOrder::getCreateTime, startOfDay)
                    .lt(BoardingOrder::getCreateTime, endOfDay);

            List<BoardingOrder> orders = orderMapper.selectList(wrapper);
            BigDecimal dayRevenue = orders.stream()
                    .map(BoardingOrder::getTotalAmount)
                    .filter(Objects::nonNull)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            dates.add(startOfDay.toLocalDate().toString());
            revenues.add(dayRevenue);
        }

        stats.put("dates", dates);
        stats.put("revenues", revenues);

        return stats;
    }

    @Override
    public Map<String, Object> getMerchantRanking(int limit) {
        Map<String, Object> ranking = new HashMap<>();

        // 查询所有商家
        List<Merchant> merchants = merchantMapper.selectList(null);

        // 统计每个商家的订单数
        List<Map<String, Object>> merchantStats = new ArrayList<>();
        for (Merchant merchant : merchants) {
            LambdaQueryWrapper<BoardingOrder> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(BoardingOrder::getMerchantId, merchant.getId())
                    .eq(BoardingOrder::getStatus, 3); // 已完成

            Long orderCount = orderMapper.selectCount(wrapper);

            Map<String, Object> stat = new HashMap<>();
            stat.put("merchantId", merchant.getId());
            stat.put("merchantName", merchant.getName());
            stat.put("orderCount", orderCount);
            merchantStats.add(stat);
        }

        // 按订单数排序
        merchantStats.sort((a, b) -> Long.compare((Long) b.get("orderCount"), (Long) a.get("orderCount")));

        // 取前N名
        ranking.put("ranking", merchantStats.subList(0, Math.min(limit, merchantStats.size())));

        return ranking;
    }

    @Override
    public Long getAbnormalAlertCount() {
        // 查询最近7天的异常记录
        LocalDateTime sevenDaysAgo = LocalDateTime.now().minusDays(7);
        LambdaQueryWrapper<HealthCheckLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(HealthCheckLog::getIsAbnormal, 1)
                .ge(HealthCheckLog::getCheckTime, sevenDaysAgo);
        return healthCheckLogMapper.selectCount(wrapper);
    }

    @Override
    public Map<String, Object> getPetHealthDistribution() {
        LocalDateTime sevenDaysAgo = LocalDateTime.now().minusDays(7);

        // 查询近7天的健康检测记录
        LambdaQueryWrapper<HealthCheckLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.ge(HealthCheckLog::getCheckTime, sevenDaysAgo);

        List<HealthCheckLog> healthLogs = healthCheckLogMapper.selectList(wrapper);

        Map<String, Object> distribution = new HashMap<>();
        distribution.put("total", healthLogs.size());

        // 按精神状态统计
        long active = healthLogs.stream().filter(h -> h.getSpirit() != null && h.getSpirit() == 1).count();
        long normal = healthLogs.stream().filter(h -> h.getSpirit() != null && h.getSpirit() == 2).count();
        long weak = healthLogs.stream().filter(h -> h.getSpirit() != null && h.getSpirit() == 3).count();

        Map<String, Long> spiritStats = new HashMap<>();
        spiritStats.put("活跃", active);
        spiritStats.put("正常", normal);
        spiritStats.put("萎靡", weak);
        distribution.put("spiritDistribution", spiritStats);

        // 异常数量
        long abnormal = healthLogs.stream().filter(h -> h.getIsAbnormal() != null && h.getIsAbnormal() == 1).count();
        distribution.put("abnormalCount", abnormal);
        distribution.put("abnormalRate", healthLogs.isEmpty() ? 0 :
                String.format("%.2f%%", (abnormal * 100.0 / healthLogs.size())));

        log.info("查询宠物健康状态分布，total={}, abnormal={}", healthLogs.size(), abnormal);
        return distribution;
    }
}
