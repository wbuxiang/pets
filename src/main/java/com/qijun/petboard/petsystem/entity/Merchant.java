package com.qijun.petboard.petsystem.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 商家/店家实体类
 */
@Data
@TableName("merchant")
public class Merchant {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 用户 ID
     */
    private Long userId;

    /**
     * 店铺名称
     */
    private String shopName;

    /**
     * 商家名称（兼容字段）
     */
    public String getName() {
        return this.shopName;
    }

    /**
     * 店铺简介
     */
    private String description;

    /**
     * 营业执照编号
     */
    private String licenseNumber;

    /**
     * 店铺地址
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
     * 联系电话
     */
    private String phone;

    /**
     * 店铺图片 URL（多张图片用逗号分隔）
     */
    private String images;

    /**
     * 服务能力类型：1-猫寄养，2-狗寄养，3-全部
     */
    private Integer serviceTypes;

    /**
     * 容纳数量
     */
    private Integer capacity;

    /**
     * 价格（元/天）
     */
    private Double price;

    /**
     * 评分
     */
    private Double rating;

    /**
     * 评价数量
     */
    private Integer reviewCount;

    /**
     * 审核状态：0-待审核，1-已通过，2-已拒绝
     */
    private Integer auditStatus;

    /**
     * 审核备注
     */
    private String auditRemark;

    /**
     * 营业状态：0-停业，1-营业
     */
    private Integer businessStatus;

    /**
     * 纬度
     */
    private Double latitude;

    /**
     * 经度
     */
    private Double longitude;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
