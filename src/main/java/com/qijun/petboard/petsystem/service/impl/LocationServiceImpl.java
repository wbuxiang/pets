package com.qijun.petboard.petsystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.qijun.petboard.petsystem.entity.Merchant;
import com.qijun.petboard.petsystem.mapper.MerchantMapper;
import com.qijun.petboard.petsystem.service.LocationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * LBS位置服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LocationServiceImpl implements LocationService {

    private final MerchantMapper merchantMapper;

    @Override
    public List<Map<String, Object>> searchNearbyMerchants(double latitude, double longitude, double radius) {
        // 查询所有营业中的商家
        LambdaQueryWrapper<Merchant> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Merchant::getAuditStatus, 1) // 已审核
                .eq(Merchant::getBusinessStatus, 1); // 营业中

        List<Merchant> allMerchants = merchantMapper.selectList(wrapper);

        // 计算距离并过滤
        List<Map<String, Object>> nearbyMerchants = new ArrayList<>();

        for (Merchant merchant : allMerchants) {
            // 如果商家有经纬度信息
            if (merchant.getLatitude() != null && merchant.getLongitude() != null) {
                double distance = calculateDistance(latitude, longitude,
                        merchant.getLatitude(), merchant.getLongitude());

                // 在半径范围内
                if (distance <= radius) {
                    Map<String, Object> merchantInfo = new HashMap<>();
                    merchantInfo.put("id", merchant.getId());
                    merchantInfo.put("shopName", merchant.getShopName());
                    merchantInfo.put("description", merchant.getDescription());
                    merchantInfo.put("address", merchant.getAddress());
                    merchantInfo.put("latitude", merchant.getLatitude());
                    merchantInfo.put("longitude", merchant.getLongitude());
                    merchantInfo.put("rating", merchant.getRating());
                    merchantInfo.put("reviewCount", merchant.getReviewCount());
                    merchantInfo.put("price", merchant.getPrice());
                    merchantInfo.put("distance", Math.round(distance * 100) / 100.0); // 保留两位小数

                    nearbyMerchants.add(merchantInfo);
                }
            }
        }

        // 按距离排序
        nearbyMerchants.sort(Comparator.comparingDouble(m -> (Double) m.get("distance")));

        log.info("搜索附近商家成功，lat={}, lon={}, radius={}km, 找到{}个商家",
                latitude, longitude, radius, nearbyMerchants.size());

        return nearbyMerchants;
    }

    @Override
    public double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        // 使用 Haversine 公式计算地球表面两点间距离
        final double R = 6371.0; // 地球半径（公里）

        double latDistance = Math.toRadians(lat2 - lat1);
        double lonDistance = Math.toRadians(lon2 - lon1);

        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(lonDistance / 2) * Math.sin(lonDistance / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return R * c;
    }

    @Override
    public void updateMerchantLocation(Long merchantId, double latitude, double longitude) {
        Merchant merchant = merchantMapper.selectById(merchantId);
        if (merchant == null) {
            throw new RuntimeException("商家不存在");
        }

        merchant.setLatitude(latitude);
        merchant.setLongitude(longitude);
        merchantMapper.updateById(merchant);

        log.info("更新商家位置成功，merchantId={}, lat={}, lon={}", merchantId, latitude, longitude);
    }
}
