package com.qijun.petboard.petsystem.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.qijun.petboard.petsystem.entity.BoardingOrder;
import org.apache.ibatis.annotations.Mapper;

/**
 * 订单 Mapper 接口
 */
@Mapper
public interface OrderMapper extends BaseMapper<BoardingOrder> {
}
