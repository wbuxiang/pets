package com.qijun.petboard.petsystem.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.qijun.petboard.petsystem.entity.Pet;

/**
 * 宠物服务接口
 */
public interface PetService {

    /**
     * 添加宠物
     */
    Pet addPet(Pet pet);

    /**
     * 删除宠物（逻辑删除）
     */
    void deletePet(Long petId, Long userId);

    /**
     * 更新宠物信息
     */
    Pet updatePet(Pet pet, Long userId);

    /**
     * 查询宠物详情
     */
    Pet getPetById(Long petId);

    /**
     * 分页查询我的宠物列表
     */
    Page<Pet> getMyPets(Long userId, int current, int size);
}
