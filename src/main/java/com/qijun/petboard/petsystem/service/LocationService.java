package com.qijun.petboard.petsystem.service;

import java.util.List;
import java.util.Map;

/**
 * LBS位置服务接口
 */
public interface LocationService {

    /**
     * 搜索附近商家（基于经纬度）
     *
     * @param latitude  纬度
     * @param longitude 经度
     * @param radius    半径（公里）
     * @return 商家列表（含距离）
     */
    List<Map<String, Object>> searchNearbyMerchants(double latitude, double longitude, double radius);

    /**
     * 计算两点间距离（单位：公里）
     */
    double calculateDistance(double lat1, double lon1, double lat2, double lon2);

    /**
     * 更新商家位置
     */
    void updateMerchantLocation(Long merchantId, double latitude, double longitude);
}
