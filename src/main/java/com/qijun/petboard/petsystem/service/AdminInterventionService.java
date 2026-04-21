package com.qijun.petboard.petsystem.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import java.util.Map;

/**
 * 管理员深度介入工具服务接口
 */
public interface AdminInterventionService {

    /**
     * 下发整改通知
     *
     * @param merchantId 商家ID
     * @param reason     整改原因
     * @param deadline   整改期限
     * @return 通知信息
     */
    Map<String, Object> issueRectificationNotice(Long merchantId, String reason, String deadline);

    /**
     * 暂停商家服务
     *
     * @param merchantId 商家ID
     * @param reason     暂停原因
     * @return 操作结果
     */
    Map<String, Object> suspendMerchant(Long merchantId, String reason);

    /**
     * 恢复商家服务
     *
     * @param merchantId 商家ID
     * @return 操作结果
     */
    Map<String, Object> resumeMerchant(Long merchantId);

    /**
     * 协调送医记录
     *
     * @param orderId       订单ID
     * @param hospitalName  医院名称
     * @param medicalRecord 病历描述
     * @param cost          医疗费用
     * @return 送医记录
     */
    Map<String, Object> coordinateMedicalTreatment(Long orderId, String hospitalName, String medicalRecord, java.math.BigDecimal cost);

    /**
     * 查询商家违规记录
     *
     * @param merchantId 商家ID
     * @return 违规记录列表
     */
    Page<Map<String, Object>> getMerchantViolationRecords(Long merchantId, int current, int size);
}
