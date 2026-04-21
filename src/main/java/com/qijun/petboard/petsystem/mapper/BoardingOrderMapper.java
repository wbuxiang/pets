package com.qijun.petboard.petsystem.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.qijun.petboard.petsystem.entity.BoardingOrder;
import org.apache.ibatis.annotations.Mapper;

/**
 * 寄养订单 Mapper
 */
@Mapper
public interface BoardingOrderMapper extends BaseMapper<BoardingOrder> {
}
