package com.qijun.petboard.petsystem.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.qijun.petboard.petsystem.entity.User;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户 Mapper 接口
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {
}
