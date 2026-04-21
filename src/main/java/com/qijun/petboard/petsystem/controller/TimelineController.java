package com.qijun.petboard.petsystem.controller;

import com.qijun.petboard.petsystem.common.Result;
import com.qijun.petboard.petsystem.entity.BathingRecord;
import com.qijun.petboard.petsystem.entity.BoardingOrder;
import com.qijun.petboard.petsystem.entity.FeedingRecord;
import com.qijun.petboard.petsystem.entity.HealthCheckLog;
import com.qijun.petboard.petsystem.service.BathingRecordService;
import com.qijun.petboard.petsystem.service.BoardingOrderService;
import com.qijun.petboard.petsystem.service.FeedingRecordService;
import com.qijun.petboard.petsystem.service.HealthCheckLogService;
import com.qijun.petboard.petsystem.util.JwtUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * 用户端-服务动态时间轴控制器（核心卖点）
 */
@Tag(name = "用户端-服务时间轴")
@RestController
@RequestMapping("/api/order/timeline")
@RequiredArgsConstructor
public class TimelineController {

    private final FeedingRecordService feedingRecordService;
    private final HealthCheckLogService healthCheckLogService;
    private final BathingRecordService bathingRecordService;
    private final BoardingOrderService orderService;
    private final JwtUtil jwtUtil;

    @Operation(summary = "获取订单服务动态时间轴")
    @GetMapping("/{orderId}")
    public Result<List<TimelineItem>> getOrderTimeline(@PathVariable Long orderId, HttpServletRequest request) {
        Long userId = jwtUtil.getUserIdFromRequest(request);

        // 验证订单属于该用户
        BoardingOrder order = orderService.getOrderById(orderId);
        if (!order.getUserId().equals(userId)) {
            return Result.error("无权查看该订单");
        }

        List<TimelineItem> timeline = new ArrayList<>();

        // 获取喂养记录
        List<FeedingRecord> feedings = feedingRecordService.getOrderFeedingRecords(orderId);
        feedings.forEach(f -> {
            TimelineItem item = new TimelineItem();
            item.setType("feeding");
            item.setTitle(getMealTypeName(f.getMealType()));
            item.setTime(f.getFeedTime());
            item.setDescription("食量：" + f.getFoodAmount() + "，食欲：" + getAppetiteName(f.getAppetite()));
            item.setImages(f.getImages());
            item.setRemark(f.getRemark());
            timeline.add(item);
        });

        // 获取健康检测记录
        List<HealthCheckLog> healthChecks = healthCheckLogService.getOrderHealthChecks(orderId);
        healthChecks.forEach(h -> {
            TimelineItem item = new TimelineItem();
            item.setType("health");
            item.setTitle("健康检测");
            item.setTime(h.getCheckTime());
            item.setDescription("体温：" + h.getTemperature() + "℃，状态：" + getSpiritName(h.getSpirit()));
            item.setImages(h.getImages());
            if (h.getIsAbnormal() == 1) {
                item.setIsAbnormal(true);
                item.setRemark("⚠️ 异常：" + h.getAbnormalDescription());
            }
            timeline.add(item);
        });

        // 获取增值服务记录
        List<BathingRecord> services = bathingRecordService.getOrderServiceRecords(orderId);
        services.forEach(s -> {
            TimelineItem item = new TimelineItem();
            item.setType("service");
            item.setTitle(s.getServiceType());
            item.setTime(s.getServiceTime());
            item.setDescription("时长：" + s.getDuration() + "分钟");
            item.setImages(s.getImages());
            item.setRemark(s.getDescription());
            timeline.add(item);
        });

        // 按时间倒序排序
        timeline.sort(Comparator.comparing(TimelineItem::getTime).reversed());

        return Result.ok(timeline);
    }

    private String getMealTypeName(Integer mealType) {
        if (mealType == null) return "未知";
        switch (mealType) {
            case 1:
                return "早餐打卡";
            case 2:
                return "午餐打卡";
            case 3:
                return "晚餐打卡";
            default:
                return "其他";
        }
    }

    private String getAppetiteName(Integer appetite) {
        if (appetite == null) return "未知";
        switch (appetite) {
            case 1:
                return "良好";
            case 2:
                return "一般";
            case 3:
                return "较差";
            default:
                return "未知";
        }
    }

    private String getSpiritName(Integer spirit) {
        if (spirit == null) return "未知";
        switch (spirit) {
            case 1:
                return "活跃";
            case 2:
                return "正常";
            case 3:
                return "萎靡";
            default:
                return "未知";
        }
    }

    @Data
    public static class TimelineItem {
        private String type; // feeding/health/service
        private String title;
        private java.time.LocalDateTime time;
        private String description;
        private String images;
        private String remark;
        private Boolean isAbnormal = false;
    }
}
