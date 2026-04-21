package com.qijun.petboard.petsystem.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 笼舍配置实体类
 */
@Data
@TableName("cage")
public class Cage {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 商家 ID
     */
    private Long merchantId;

    /**
     * 笼舍名称
     */
    private String cageName;

    /**
     * 笼舍类型：1-猫笼，2-狗笼（小型），3-狗笼（中型），4-狗笼（大型），5-豪华套房
     */
    private Integer cageType;

    /**
     * 总数量
     */
    private Integer totalCount;

    /**
     * 可用数量
     */
    private Integer availableCount;

    /**
     * 基础价格（元/天）
     */
    private BigDecimal basePrice;

    /**
     * 笼舍描述
     */
    private String description;

    /**
     * 笼舍图片
     */
    private String images;

    /**
     * 状态：0-停用，1-启用
     */
    private Integer status;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
