package com.qijun.petboard.petsystem.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 额外费用实体类
 */
@Data
@TableName("extra_charge")
public class ExtraCharge {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 关联订单 ID
     */
    private Long orderId;

    /**
     * 费用类型：1-送医费用，2-额外服务，3-其他
     */
    private Integer chargeType;

    /**
     * 费用金额
     */
    private BigDecimal amount;

    /**
     * 费用说明
     */
    private String description;

    /**
     * 相关凭证图片
     */
    private String images;

    /**
     * 状态：0-待确认，1-已确认，2-已拒绝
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
