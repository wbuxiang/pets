package com.qijun.petboard.petsystem.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 喂养记录实体类
 */
@Data
@TableName("feeding_record")
public class FeedingRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 关联订单 ID
     */
    private Long orderId;

    /**
     * 餐次：1-早餐，2-午餐，3-晚餐
     */
    private Integer mealType;

    /**
     * 喂食时间
     */
    private LocalDateTime feedTime;

    /**
     * 食量描述
     */
    private String foodAmount;

    /**
     * 食欲：1-良好，2-一般，3-较差
     */
    private Integer appetite;

    /**
     * 喂食照片
     */
    private String images;

    /**
     * 备注
     */
    private String remark;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}
