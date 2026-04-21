package com.qijun.petboard.petsystem.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.qijun.petboard.petsystem.entity.Board;
import org.apache.ibatis.annotations.Mapper;

/**
 * 看板 Mapper 接口
 */
@Mapper
public interface BoardMapper extends BaseMapper<Board> {
}
