package com.qijun.petboard.petsystem.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 健康检测实体类
 */
@Data
@TableName("health_check_log")
public class HealthCheckLog {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 关联订单 ID
     */
    private Long orderId;

    /**
     * 检测时间
     */
    private LocalDateTime checkTime;

    /**
     * 体温（℃）
     */
    private BigDecimal temperature;

    /**
     * 精神状态：1-活跃，2-正常，3-萎靡
     */
    private Integer spirit;

    /**
     * 粪便状态：1-正常，2-稀软，3-异常
     */
    private Integer stool;

    /**
     * 是否异常：0-否，1-是
     */
    private Integer isAbnormal;

    /**
     * 异常描述
     */
    private String abnormalDescription;

    /**
     * 检测照片
     */
    private String images;

    /**
     * 检测人
     */
    private String handler;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}
