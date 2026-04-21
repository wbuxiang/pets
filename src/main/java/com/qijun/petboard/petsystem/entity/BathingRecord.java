package com.qijun.petboard.petsystem.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 增值服务记录实体类
 */
@Data
@TableName("bathing_record")
public class BathingRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 关联订单 ID
     */
    private Long orderId;

    /**
     * 服务类型：洗澡/遛玩/美容/其他
     */
    private String serviceType;

    /**
     * 服务时间
     */
    private LocalDateTime serviceTime;

    /**
     * 服务时长（分钟）
     */
    private Integer duration;

    /**
     * 服务描述
     */
    private String description;

    /**
     * 服务照片/视频
     */
    private String images;

    /**
     * 服务人
     */
    private String handler;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}
