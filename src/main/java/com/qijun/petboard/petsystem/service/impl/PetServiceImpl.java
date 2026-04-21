package com.qijun.petboard.petsystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.qijun.petboard.petsystem.entity.Pet;
import com.qijun.petboard.petsystem.mapper.PetMapper;
import com.qijun.petboard.petsystem.service.PetService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 宠物服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PetServiceImpl implements PetService {

    private final PetMapper petMapper;

    @Override
    public Pet addPet(Pet pet) {
        pet.setStatus(1);
        petMapper.insert(pet);
        log.info("添加宠物成功，petId={}, userId={}, name={}", pet.getId(), pet.getUserId(), pet.getName());
        return pet;
    }

    @Override
    public void deletePet(Long petId, Long userId) {
        Pet pet = petMapper.selectById(petId);
        if (pet == null) {
            throw new RuntimeException("宠物不存在");
        }
        if (!pet.getUserId().equals(userId)) {
            throw new RuntimeException("无权操作该宠物");
        }
        pet.setStatus(0);
        petMapper.updateById(pet);
        log.info("删除宠物成功，petId={}", petId);
    }

    @Override
    public Pet updatePet(Pet pet, Long userId) {
        Pet existingPet = petMapper.selectById(pet.getId());
        if (existingPet == null) {
            throw new RuntimeException("宠物不存在");
        }
        if (!existingPet.getUserId().equals(userId)) {
            throw new RuntimeException("无权操作该宠物");
        }
        pet.setUserId(userId); // 确保 userId 不被修改
        petMapper.updateById(pet);
        log.info("更新宠物成功，petId={}", pet.getId());
        return petMapper.selectById(pet.getId());
    }

    @Override
    public Pet getPetById(Long petId) {
        Pet pet = petMapper.selectById(petId);
        if (pet == null) {
            throw new RuntimeException("宠物不存在");
        }
        return pet;
    }

    @Override
    public Page<Pet> getMyPets(Long userId, int current, int size) {
        Page<Pet> page = new Page<>(current, size);
        LambdaQueryWrapper<Pet> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Pet::getUserId, userId)
                .eq(Pet::getStatus, 1)
                .orderByDesc(Pet::getCreateTime);
        return petMapper.selectPage(page, wrapper);
    }
}
