package com.qijun.petboard.petsystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.qijun.petboard.petsystem.entity.Cage;
import com.qijun.petboard.petsystem.mapper.CageMapper;
import com.qijun.petboard.petsystem.service.CageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 笼舍服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CageServiceImpl implements CageService {

    private final CageMapper cageMapper;

    @Override
    public Cage addCage(Cage cage) {
        cage.setStatus(1);
        cageMapper.insert(cage);
        log.info("添加笼舍成功，cageId={}, merchantId={}, cageName={}", cage.getId(), cage.getMerchantId(), cage.getCageName());
        return cage;
    }

    @Override
    public Cage updateCage(Cage cage) {
        Cage existing = cageMapper.selectById(cage.getId());
        if (existing == null) {
            throw new RuntimeException("笼舍不存在");
        }
        cageMapper.updateById(cage);
        log.info("更新笼舍成功，cageId={}", cage.getId());
        return cageMapper.selectById(cage.getId());
    }

    @Override
    public void deleteCage(Long cageId) {
        Cage cage = cageMapper.selectById(cageId);
        if (cage == null) {
            throw new RuntimeException("笼舍不存在");
        }
        cageMapper.deleteById(cageId);
        log.info("删除笼舍成功，cageId={}", cageId);
    }

    @Override
    public Cage getCageById(Long cageId) {
        Cage cage = cageMapper.selectById(cageId);
        if (cage == null) {
            throw new RuntimeException("笼舍不存在");
        }
        return cage;
    }

    @Override
    public Page<Cage> getMerchantCages(Long merchantId, int current, int size) {
        Page<Cage> page = new Page<>(current, size);
        LambdaQueryWrapper<Cage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Cage::getMerchantId, merchantId)
                .orderByDesc(Cage::getCreateTime);
        return cageMapper.selectPage(page, wrapper);
    }

    @Override
    public void updateCageInventory(Long cageId, int change) {
        Cage cage = cageMapper.selectById(cageId);
        if (cage == null) {
            throw new RuntimeException("笼舍不存在");
        }
        int newAvailable = cage.getAvailableCount() + change;
        if (newAvailable < 0 || newAvailable > cage.getTotalCount()) {
            throw new RuntimeException("库存不足或超出上限");
        }
        cage.setAvailableCount(newAvailable);
        cageMapper.updateById(cage);
        log.info("更新笼舍库存，cageId={}, change={}, newAvailable={}", cageId, change, newAvailable);
    }
}
