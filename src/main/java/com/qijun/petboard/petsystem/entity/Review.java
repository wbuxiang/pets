package com.qijun.petboard.petsystem.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 评价实体类
 */
@Data
@TableName("review")
public class Review {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 关联订单 ID
     */
    private Long orderId;

    /**
     * 评价用户 ID
     */
    private Long userId;

    /**
     * 被评价商家 ID
     */
    private Long merchantId;

    /**
     * 综合评分（1-5分）
     */
    private Integer overallRating;

    /**
     * 服务态度评分（1-5分）
     */
    private Integer serviceAttitude;

    /**
     * 环境幧生评分（1-5分）
     */
    private Integer environmentHygiene;

    /**
     * 宠物状态评分（1-5分）
     */
    private Integer petStatus;

    /**
     * 是否匿名：0-否，1-是
     */
    private Integer isAnonymous;

    /**
     * 评价内容
     */
    private String content;

    /**
     * 评价图片（多张用逗号分隔）
     */
    private String images;

    /**
     * 商家回复内容
     */
    private String reply;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 商家回复时间
     */
    private LocalDateTime replyTime;
}
