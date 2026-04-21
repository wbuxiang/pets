package com.qijun.petboard.petsystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.qijun.petboard.petsystem.entity.BoardingOrder;
import com.qijun.petboard.petsystem.entity.Cage;
import com.qijun.petboard.petsystem.mapper.BoardingOrderMapper;
import com.qijun.petboard.petsystem.mapper.CageMapper;
import com.qijun.petboard.petsystem.service.ScheduleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 智能预约调度服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ScheduleServiceImpl implements ScheduleService {

    private final CageMapper cageMapper;
    private final BoardingOrderMapper orderMapper;

    @Override
    public boolean checkCageAvailability(Long cageId, LocalDateTime startTime, LocalDateTime endTime) {
        Cage cage = cageMapper.selectById(cageId);
        if (cage == null || cage.getStatus() != 1) {
            return false; // 笼舍不存在或已停用
        }

        if (cage.getAvailableCount() <= 0) {
            return false; // 无可用库存
        }

        // 检查该时间段是否有冲突订单
        LambdaQueryWrapper<BoardingOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BoardingOrder::getCageId, cageId)
                .in(BoardingOrder::getStatus, Arrays.asList(1, 2)) // 已接单、进行中
                .lt(BoardingOrder::getStartTime, endTime) // 开始时间 < 新订单结束时间
                .gt(BoardingOrder::getEndTime, startTime); // 结束时间 > 新订单开始时间

        Long conflictCount = orderMapper.selectCount(wrapper);
        return conflictCount < cage.getAvailableCount();
    }

    @Override
    public List<Map<String, Object>> recommendCages(Long merchantId, Integer petType, LocalDateTime startTime, LocalDateTime endTime) {
        // 查询商家的所有可用笼舍
        LambdaQueryWrapper<Cage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Cage::getMerchantId, merchantId)
                .eq(Cage::getStatus, 1); // 营业中

        List<Cage> allCages = cageMapper.selectList(wrapper);

        // 过滤匹配的笼舍类型
        List<Cage> matchedCages = allCages.stream()
                .filter(cage -> isCageTypeMatch(cage.getCageType(), petType))
                .collect(Collectors.toList());

        // 检查可用性并排序
        List<Map<String, Object>> availableCages = new ArrayList<>();

        for (Cage cage : matchedCages) {
            boolean isAvailable = checkCageAvailability(cage.getId(), startTime, endTime);

            if (isAvailable) {
                Map<String, Object> cageInfo = new HashMap<>();
                cageInfo.put("cageId", cage.getId());
                cageInfo.put("cageName", cage.getCageName());
                cageInfo.put("cageType", cage.getCageType());
                cageInfo.put("basePrice", cage.getBasePrice());
                cageInfo.put("availableCount", cage.getAvailableCount());
                cageInfo.put("matchScore", calculateMatchScore(cage, petType)); // 匹配度评分

                availableCages.add(cageInfo);
            }
        }

        // 按匹配度评分降序排序
        availableCages.sort((a, b) -> {
            int scoreA = (int) a.get("matchScore");
            int scoreB = (int) b.get("matchScore");
            return Integer.compare(scoreB, scoreA);
        });

        log.info("智能推荐笼舍，merchantId={}, petType={}, 可用数量={}", merchantId, petType, availableCages.size());
        return availableCages;
    }

    @Override
    @Transactional
    public Long autoAssignCage(Long orderId, Long merchantId, Integer petType, LocalDateTime startTime, LocalDateTime endTime) {
        // 获取推荐笼舍列表
        List<Map<String, Object>> recommendedCages = recommendCages(merchantId, petType, startTime, endTime);

        if (recommendedCages.isEmpty()) {
            throw new RuntimeException("暂无可用笼舍，请稍后重试");
        }

        // 分配最优笼舍（匹配度最高的）
        Long assignedCageId = (Long) recommendedCages.get(0).get("cageId");

        // 更新订单
        BoardingOrder order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }

        order.setCageId(assignedCageId);
        orderMapper.updateById(order);

        // 扣减笼舍库存
        Cage cage = cageMapper.selectById(assignedCageId);
        cage.setAvailableCount(cage.getAvailableCount() - 1);
        cageMapper.updateById(cage);

        log.info("自动分配笼舍成功，orderId={}, cageId={}", orderId, assignedCageId);
        return assignedCageId;
    }

    @Override
    @Transactional
    public void releaseCage(Long orderId) {
        BoardingOrder order = orderMapper.selectById(orderId);
        if (order == null || order.getCageId() == null) {
            return;
        }

        Cage cage = cageMapper.selectById(order.getCageId());
        if (cage != null) {
            cage.setAvailableCount(cage.getAvailableCount() + 1);
            cageMapper.updateById(cage);
            log.info("释放笼舍成功，orderId={}, cageId={}, 当前可用={}",
                    orderId, cage.getId(), cage.getAvailableCount());
        }

        // 清除订单的笼舍关联
        order.setCageId(null);
        orderMapper.updateById(order);
    }

    @Override
    public List<Map<String, Object>> getCageOccupancyTimeline(Long cageId) {
        Cage cage = cageMapper.selectById(cageId);
        if (cage == null) {
            throw new RuntimeException("笼舍不存在");
        }

        // 查询未来7天的订单
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime sevenDaysLater = now.plusDays(7);

        LambdaQueryWrapper<BoardingOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BoardingOrder::getCageId, cageId)
                .in(BoardingOrder::getStatus, Arrays.asList(1, 2, 3)) // 已接单、进行中、已完成
                .ge(BoardingOrder::getStartTime, now)
                .le(BoardingOrder::getEndTime, sevenDaysLater)
                .orderByAsc(BoardingOrder::getStartTime);

        List<BoardingOrder> orders = orderMapper.selectList(wrapper);

        // 组装时间轴
        List<Map<String, Object>> timeline = new ArrayList<>();
        for (BoardingOrder order : orders) {
            Map<String, Object> slot = new HashMap<>();
            slot.put("orderId", order.getId());
            slot.put("orderNo", order.getOrderNo());
            slot.put("startTime", order.getStartTime());
            slot.put("endTime", order.getEndTime());
            slot.put("status", order.getStatus());
            slot.put("petId", order.getPetId());

            timeline.add(slot);
        }

        log.info("查询笼舍占用时间轴，cageId={}, 订单数={}", cageId, timeline.size());
        return timeline;
    }

    /**
     * 判断笼舍类型是否匹配宠物类型
     *
     * @param cageType 笼舍类型：1-猫笼，2-狗笼（小型），3-狗笼（中型），4-狗笼（大型），5-豪华套房
     * @param petType  宠物类型：1-猫，2-狗
     */
    private boolean isCageTypeMatch(Integer cageType, Integer petType) {
        if (cageType == null || petType == null) {
            return false;
        }

        if (petType == 1) {
            // 猫：只能住猫笼或豪华套房
            return cageType == 1 || cageType == 5;
        } else if (petType == 2) {
            // 狗：可以住狗笼或豪华套房
            return cageType >= 2 && cageType <= 5;
        }

        return false;
    }

    /**
     * 计算匹配度评分
     *
     * @param cage    笼舍
     * @param petType 宠物类型
     * @return 评分（越高越匹配）
     */
    private int calculateMatchScore(Cage cage, Integer petType) {
        int score = 0;

        // 基础分：库存越多评分越高
        score += cage.getAvailableCount() * 10;

        // 类型匹配加分
        if (petType == 1 && cage.getCageType() == 1) {
            score += 50; // 猫住猫笼
        } else if (petType == 2 && cage.getCageType() >= 2 && cage.getCageType() <= 4) {
            score += 50; // 狗住狗笼
        } else if (cage.getCageType() == 5) {
            score += 30; // 豪华套房（通用但价格高）
        }

        // 价格加分：价格越低评分越高
        score += (100 - cage.getBasePrice().intValue()) / 10;

        return score;
    }
}
