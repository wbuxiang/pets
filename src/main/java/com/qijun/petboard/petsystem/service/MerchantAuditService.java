package com.qijun.petboard.petsystem.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.qijun.petboard.petsystem.entity.Merchant;

/**
 * 商家资质审核服务接口
 */
public interface MerchantAuditService {

    /**
     * 提交商家资质审核申请
     */
    Merchant submitAudit(Merchant merchant);

    /**
     * 审核商家资质（管理员）
     *
     * @param merchantId  商家ID
     * @param auditStatus 审核状态：1-通过，2-拒绝
     * @param auditRemark 审核备注
     * @return 更新后的商家信息
     */
    Merchant auditMerchant(Long merchantId, Integer auditStatus, String auditRemark);

    /**
     * 查询商家审核状态
     */
    Merchant getAuditStatus(Long merchantId);

    /**
     * 分页查询待审核商家列表（管理员）
     */
    Page<Merchant> getPendingAudits(int current, int size);

    /**
     * 分页查询所有商家审核列表（管理员）
     */
    Page<Merchant> getAllAudits(Integer auditStatus, int current, int size);
}
