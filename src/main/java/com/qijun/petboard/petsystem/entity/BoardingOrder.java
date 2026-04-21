package com.qijun.petboard.petsystem.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 寄养订单实体类
 */
@Data
@TableName("boarding_order")
public class BoardingOrder {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 订单编号（展示用）
     */
    private String orderNo;

    /**
     * 下单用户 ID
     */
    private Long userId;

    /**
     * 接单商家 ID
     */
    private Long merchantId;

    /**
     * 关联宠物 ID
     */
    private Long petId;

    /**
     * 分配笼舍 ID
     */
    private Long cageId;

    /**
     * 寄养开始时间
     */
    private LocalDateTime startTime;

    /**
     * 寄养结束时间
     */
    private LocalDateTime endTime;

    /**
     * 订单总价（元）
     */
    private BigDecimal totalPrice;

    /**
     * 订单总金额（兼容字段）
     */
    public BigDecimal getTotalAmount() {
        return this.totalPrice;
    }

    /**
     * 订单状态：0-待接单，1-已接单，2-进行中，3-已完成，4-已取消
     */
    private Integer status;

    /**
     * 协议是否已签署：0-否，1-是
     */
    private Integer agreementSigned;

    /**
     * 保险是否已购买：0-否，1-是
     */
    private Integer insurancePurchased;

    /**
     * 保险单号
     */
    private String insurancePolicyNo;

    /**
     * 备注
     */
    private String remark;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
