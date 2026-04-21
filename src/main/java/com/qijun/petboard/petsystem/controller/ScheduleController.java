package com.qijun.petboard.petsystem.controller;

import com.qijun.petboard.petsystem.common.Result;
import com.qijun.petboard.petsystem.service.ScheduleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 智能预约调度控制器
 */
@Tag(name = "智能预约调度")
@RestController
@RequestMapping("/api/schedule")
@RequiredArgsConstructor
public class ScheduleController {

    private final ScheduleService scheduleService;

    @Operation(summary = "检查笼舍可用性")
    @GetMapping("/cage/{cageId}/availability")
    public Result<Boolean> checkCageAvailability(
            @PathVariable Long cageId,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime) {
        boolean available = scheduleService.checkCageAvailability(cageId, startTime, endTime);
        return Result.ok(available);
    }

    @Operation(summary = "智能推荐可用笼舍")
    @GetMapping("/recommend")
    public Result<List<Map<String, Object>>> recommendCages(
            @RequestParam Long merchantId,
            @RequestParam Integer petType,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime) {
        return Result.ok(scheduleService.recommendCages(merchantId, petType, startTime, endTime));
    }

    @Operation(summary = "自动分配笼舍")
    @PostMapping("/assign")
    public Result<Long> autoAssignCage(
            @RequestParam Long orderId,
            @RequestParam Long merchantId,
            @RequestParam Integer petType,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime) {
        Long cageId = scheduleService.autoAssignCage(orderId, merchantId, petType, startTime, endTime);
        return Result.ok(cageId);
    }

    @Operation(summary = "释放笼舍")
    @PostMapping("/release/{orderId}")
    public Result<Void> releaseCage(@PathVariable Long orderId) {
        scheduleService.releaseCage(orderId);
        return Result.ok();
    }

    @Operation(summary = "查看笼舍占用时间轴")
    @GetMapping("/cage/{cageId}/timeline")
    public Result<List<Map<String, Object>>> getCageOccupancyTimeline(@PathVariable Long cageId) {
        return Result.ok(scheduleService.getCageOccupancyTimeline(cageId));
    }
}
