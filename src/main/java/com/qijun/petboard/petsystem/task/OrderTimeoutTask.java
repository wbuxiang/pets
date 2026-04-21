package com.qijun.petboard.petsystem.task;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.qijun.petboard.petsystem.entity.BoardingOrder;
import com.qijun.petboard.petsystem.entity.Cage;
import com.qijun.petboard.petsystem.mapper.BoardingOrderMapper;
import com.qijun.petboard.petsystem.mapper.CageMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单超时自动取消定时任务
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OrderTimeoutTask {

    private final BoardingOrderMapper orderMapper;
    private final CageMapper cageMapper;

    /**
     * 每10分钟执行一次
     * 检查待接单订单是否超时30分钟未接单
     */
    @Scheduled(fixedRate = 600000) // 10分钟
    @Transactional
    public void cancelTimeoutOrders() {
        log.info("开始执行订单超时检测任务...");

        // 查询30分钟前创建的待接单订单
        LocalDateTime timeoutThreshold = LocalDateTime.now().minusMinutes(30);

        LambdaQueryWrapper<BoardingOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BoardingOrder::getStatus, 0) // 待接单
                .lt(BoardingOrder::getCreateTime, timeoutThreshold);

        List<BoardingOrder> timeoutOrders = orderMapper.selectList(wrapper);

        if (timeoutOrders.isEmpty()) {
            log.info("无超时订单，任务完成");
            return;
        }

        log.info("发现{}个超时订单，开始自动取消...", timeoutOrders.size());

        int successCount = 0;
        int failCount = 0;

        for (BoardingOrder order : timeoutOrders) {
            try {
                // 取消订单
                order.setStatus(4); // 已取消
                orderMapper.updateById(order);

                // 如果订单已分配笼舍，释放笼舍库存
                if (order.getCageId() != null) {
                    releaseCageInventory(order.getCageId());
                }

                successCount++;
                log.info("订单{}已自动取消（超时30分钟未接单）", order.getOrderNo());

            } catch (Exception e) {
                failCount++;
                log.error("取消订单{}失败: {}", order.getOrderNo(), e.getMessage());
            }
        }

        log.info("订单超时检测任务完成，成功{}个，失败{}个", successCount, failCount);
    }

    /**
     * 释放笼舍库存
     */
    private void releaseCageInventory(Long cageId) {
        Cage cage = cageMapper.selectById(cageId);
        if (cage != null) {
            cage.setAvailableCount(cage.getAvailableCount() + 1);
            cageMapper.updateById(cage);
            log.info("释放笼舍库存成功，cageId={}, 当前可用={}", cageId, cage.getAvailableCount());
        }
    }
}
