package com.qijun.petboard.petsystem.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.qijun.petboard.petsystem.entity.Cage;

/**
 * 笼舍服务接口
 */
public interface CageService {

    /**
     * 添加笼舍配置
     */
    Cage addCage(Cage cage);

    /**
     * 更新笼舍配置
     */
    Cage updateCage(Cage cage);

    /**
     * 删除笼舍
     */
    void deleteCage(Long cageId);

    /**
     * 查询笼舍详情
     */
    Cage getCageById(Long cageId);

    /**
     * 分页查询商家笼舍列表
     */
    Page<Cage> getMerchantCages(Long merchantId, int current, int size);

    /**
     * 更新笼舍库存
     */
    void updateCageInventory(Long cageId, int change);
}
