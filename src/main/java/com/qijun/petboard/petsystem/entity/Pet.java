package com.qijun.petboard.petsystem.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 宠物实体类
 */
@Data
@TableName("pet")
public class Pet {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 用户 ID
     */
    private Long userId;

    /**
     * 宠物名称
     */
    private String name;

    /**
     * 宠物类型：1-猫，2-狗，3-其他
     */
    private Integer type;

    /**
     * 品种
     */
    private String breed;

    /**
     * 年龄（岁）
     */
    private Double age;

    /**
     * 性别：0-母，1-公
     */
    private Integer gender;

    /**
     * 体重（kg）
     */
    private Double weight;

    /**
     * 性格描述
     */
    private String description;

    /**
     * 是否绝育：0-否，1-是
     */
    private Integer neutered;

    /**
     * 疫苗接种情况
     */
    private String vaccination;

    /**
     * 宠物照片 URL（多张图片用逗号分隔）
     */
    private String images;

    /**
     * 状态：0-禁用，1-正常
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
