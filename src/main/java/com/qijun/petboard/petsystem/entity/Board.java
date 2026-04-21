package com.qijun.petboard.petsystem.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 寄养服务看板（帖子）实体类
 */
@Data
@TableName("board")
public class Board {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 商家 ID
     */
    private Long merchantId;

    /**
     * 用户 ID（普通用户发布的需求）
     */
    private Long userId;

    /**
     * 标题
     */
    private String title;

    /**
     * 内容描述
     */
    private String content;

    /**
     * 宠物类型：1-猫，2-狗，3-其他
     */
    private Integer petType;

    /**
     * 寄养类型：0-找寄养，1-提供寄养
     */
    private Integer boardType;

    /**
     * 需求日期（开始时间）
     */
    private LocalDateTime startDate;

    /**
     * 需求日期（结束时间）
     */
    private LocalDateTime endDate;

    /**
     * 期望价格（元/天）
     */
    private Double expectedPrice;

    /**
     * 实际价格（元/天）
     */
    private Double actualPrice;

    /**
     * 需求地址
     */
    private String address;

    /**
     * 省份
     */
    private String province;

    /**
     * 城市
     */
    private String city;

    /**
     * 区县
     */
    private String district;

    /**
     * 特殊需求说明
     */
    private String specialRequirements;

    /**
     * 图片 URL（多张图片用逗号分隔）
     */
    private String images;

    /**
     * 状态：0-关闭，1-进行中，2-已完成
     */
    private Integer status;

    /**
     * 浏览量
     */
    private Integer views;

    /**
     * 联系次数
     */
    private Integer contacts;

    /**
     * 置顶状态：0-否，1-是
     */
    private Integer top;

    /**
     * 审核状态：0-待审核，1-已通过，2-已拒绝
     */
    private Integer auditStatus;

    /**
     * 审核备注
     */
    private String auditRemark;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
