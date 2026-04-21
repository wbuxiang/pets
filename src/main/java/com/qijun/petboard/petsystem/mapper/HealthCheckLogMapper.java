package com.qijun.petboard.petsystem.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.qijun.petboard.petsystem.entity.HealthCheckLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 健康检测 Mapper
 */
@Mapper
public interface HealthCheckLogMapper extends BaseMapper<HealthCheckLog> {
}
