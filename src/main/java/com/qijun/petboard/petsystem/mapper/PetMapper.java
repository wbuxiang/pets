package com.qijun.petboard.petsystem.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.qijun.petboard.petsystem.entity.Pet;
import org.apache.ibatis.annotations.Mapper;

/**
 * 宠物 Mapper 接口
 */
@Mapper
public interface PetMapper extends BaseMapper<Pet> {
}
