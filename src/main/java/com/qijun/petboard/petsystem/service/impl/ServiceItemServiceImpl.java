package com.qijun.petboard.petsystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.qijun.petboard.petsystem.entity.ServiceItem;
import com.qijun.petboard.petsystem.mapper.ServiceItemMapper;
import com.qijun.petboard.petsystem.service.ServiceItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 服务项目 Service 实现类
 */
@Service
public class ServiceItemServiceImpl implements ServiceItemService {

    @Autowired
    private ServiceItemMapper serviceItemMapper;

    @Override
    public ServiceItem addService(ServiceItem serviceItem) {
        serviceItem.setStatus(1); // 默认上架
        serviceItem.setCreateTime(LocalDateTime.now());
        serviceItem.setUpdateTime(LocalDateTime.now());
        serviceItemMapper.insert(serviceItem);
        return serviceItem;
    }

    @Override
    public boolean updateService(ServiceItem serviceItem) {
        // 校验服务是否属于该商家
        ServiceItem existing = serviceItemMapper.selectById(serviceItem.getId());
        if (existing == null) {
            throw new RuntimeException("服务项目不存在");
        }
        if (!existing.getMerchantId().equals(serviceItem.getMerchantId())) {
            throw new RuntimeException("无权修改其他商家的服务");
        }
        serviceItem.setUpdateTime(LocalDateTime.now());
        return serviceItemMapper.updateById(serviceItem) > 0;
    }

    @Override
    public boolean deleteService(Long id, Long merchantId) {
        // 校验服务是否属于该商家
        ServiceItem existing = serviceItemMapper.selectById(id);
        if (existing == null) {
            throw new RuntimeException("服务项目不存在");
        }
        if (!existing.getMerchantId().equals(merchantId)) {
            throw new RuntimeException("无权删除其他商家的服务");
        }
        return serviceItemMapper.deleteById(id) > 0;
    }

    @Override
    public boolean toggleStatus(Long id, Integer status, Long merchantId) {
        // 校验服务是否属于该商家
        ServiceItem existing = serviceItemMapper.selectById(id);
        if (existing == null) {
            throw new RuntimeException("服务项目不存在");
        }
        if (!existing.getMerchantId().equals(merchantId)) {
            throw new RuntimeException("无权操作其他商家的服务");
        }
        LambdaUpdateWrapper<ServiceItem> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(ServiceItem::getId, id)
                .set(ServiceItem::getStatus, status)
                .set(ServiceItem::getUpdateTime, LocalDateTime.now());
        return serviceItemMapper.update(null, updateWrapper) > 0;
    }

    @Override
    public List<ServiceItem> listByMerchantId(Long merchantId) {
        // 公开接口：只返回上架状态的服务
        LambdaQueryWrapper<ServiceItem> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ServiceItem::getMerchantId, merchantId)
                .eq(ServiceItem::getStatus, 1)
                .orderByDesc(ServiceItem::getCreateTime);
        return serviceItemMapper.selectList(queryWrapper);
    }

    @Override
    public List<ServiceItem> listAllByMerchantId(Long merchantId) {
        // 商家管理端：返回所有服务（含下架）
        LambdaQueryWrapper<ServiceItem> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ServiceItem::getMerchantId, merchantId)
                .orderByDesc(ServiceItem::getCreateTime);
        return serviceItemMapper.selectList(queryWrapper);
    }
}
