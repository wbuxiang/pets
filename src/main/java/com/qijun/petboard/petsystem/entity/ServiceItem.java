package com.qijun.petboard.petsystem.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 服务项目实体类（商家提供的具体服务）
 */
@Data
@TableName("service_item")
public class ServiceItem {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 商家 ID
     */
    private Long merchantId;

    /**
     * 服务名称
     */
    private String serviceName;

    /**
     * 服务类型：寄养、接送、美容
     */
    private String serviceType;

    /**
     * 价格（元）
     */
    private BigDecimal price;

    /**
     * 服务描述
     */
    private String description;

    /**
     * 状态：0-下架，1-上架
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
