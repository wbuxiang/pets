package com.qijun.petboard.petsystem.controller;

import com.qijun.petboard.petsystem.common.Result;
import com.qijun.petboard.petsystem.service.LocationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * LBS位置服务控制器
 */
@Tag(name = "LBS位置服务")
@RestController
@RequestMapping("/api/location")
@RequiredArgsConstructor
public class LocationController {

    private final LocationService locationService;

    @Operation(summary = "搜索附近商家")
    @GetMapping("/nearby-merchants")
    public Result<List<Map<String, Object>>> searchNearbyMerchants(
            @RequestParam double latitude,
            @RequestParam double longitude,
            @RequestParam(defaultValue = "10") double radius) {
        return Result.ok(locationService.searchNearbyMerchants(latitude, longitude, radius));
    }

    @Operation(summary = "计算两点间距离")
    @GetMapping("/distance")
    public Result<Double> calculateDistance(
            @RequestParam double lat1,
            @RequestParam double lon1,
            @RequestParam double lat2,
            @RequestParam double lon2) {
        double distance = locationService.calculateDistance(lat1, lon1, lat2, lon2);
        return Result.ok(Math.round(distance * 100) / 100.0);
    }

    @Operation(summary = "更新商家位置")
    @PutMapping("/merchant/{merchantId}/location")
    public Result<Void> updateMerchantLocation(
            @PathVariable Long merchantId,
            @RequestParam double latitude,
            @RequestParam double longitude) {
        locationService.updateMerchantLocation(merchantId, latitude, longitude);
        return Result.ok();
    }
}
