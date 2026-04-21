package com.qijun.petboard.petsystem.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 员工实体类
 */
@Data
@TableName("employee")
public class Employee {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 所属商家ID
     */
    private Long merchantId;

    /**
     * 员工姓名
     */
    private String name;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 身份证号
     */
    private String idCard;

    /**
     * 职位：1-店长，2-护理员，3-清洁员，4-其他
     */
    private Integer position;

    /**
     * 当前负载订单数
     */
    private Integer currentLoad;

    /**
     * 最大负载订单数
     */
    private Integer maxLoad;

    /**
     * 状态：0-离职，1-在职
     */
    private Integer status;

    /**
     * 入职日期
     */
    private LocalDateTime hireDate;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
