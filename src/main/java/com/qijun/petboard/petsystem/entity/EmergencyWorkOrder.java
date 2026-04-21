package com.qijun.petboard.petsystem.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 应急工单实体类
 */
@Data
@TableName("emergency_work_order")
public class EmergencyWorkOrder {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 关联订单 ID
     */
    private Long orderId;

    /**
     * 关联商家 ID
     */
    private Long merchantId;

    /**
     * 发起人 ID
     */
    private Long userId;

    /**
     * 工单类型：1-健康异常，2-投诉，3-退款申请，4-其他
     */
    private Integer workOrderType;

    /**
     * 获取工单类型（兼容方法）
     */
    public Integer getType() {
        return this.workOrderType;
    }

    /**
     * 工单标题
     */
    private String title;

    /**
     * 详细描述
     */
    private String description;

    /**
     * 相关图片凭证
     */
    private String images;

    /**
     * 状态：0-待处理，1-处理中，2-已解决，3-已关闭
     */
    private Integer status;

    /**
     * 处理人ID（管理员）
     */
    private Long handlerId;

    /**
     * 处理结果
     */
    private String handleResult;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

    /**
     * 处理时间
     */
    private LocalDateTime handleTime;
}
