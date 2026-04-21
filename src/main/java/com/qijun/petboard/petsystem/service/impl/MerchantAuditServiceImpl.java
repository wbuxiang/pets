package com.qijun.petboard.petsystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.qijun.petboard.petsystem.entity.Merchant;
import com.qijun.petboard.petsystem.mapper.MerchantMapper;
import com.qijun.petboard.petsystem.service.MerchantAuditService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 商家资质审核服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MerchantAuditServiceImpl implements MerchantAuditService {

    private final MerchantMapper merchantMapper;

    @Override
    @Transactional
    public Merchant submitAudit(Merchant merchant) {
        // 检查是否已存在
        if (merchant.getId() != null) {
            Merchant existing = merchantMapper.selectById(merchant.getId());
            if (existing != null) {
                // 更新商家信息
                merchant.setAuditStatus(0); // 重置为待审核
                merchant.setAuditRemark(null);
                merchantMapper.updateById(merchant);
                log.info("商家更新资质信息并提交审核，merchantId={}, shopName={}", merchant.getId(), merchant.getShopName());
                return merchant;
            }
        }

        // 新增商家资质申请
        merchant.setAuditStatus(0); // 待审核
        merchant.setBusinessStatus(0); // 审核通过前默认停业
        merchantMapper.insert(merchant);

        log.info("商家提交资质审核申请，merchantId={}, shopName={}", merchant.getId(), merchant.getShopName());
        return merchant;
    }

    @Override
    @Transactional
    public Merchant auditMerchant(Long merchantId, Integer auditStatus, String auditRemark) {
        if (auditStatus != 1 && auditStatus != 2) {
            throw new RuntimeException("审核状态错误：1-通过，2-拒绝");
        }

        Merchant merchant = merchantMapper.selectById(merchantId);
        if (merchant == null) {
            throw new RuntimeException("商家不存在");
        }

        if (merchant.getAuditStatus() != 0) {
            throw new RuntimeException("该商家已审核，无法重复审核");
        }

        // 更新审核状态
        merchant.setAuditStatus(auditStatus);
        merchant.setAuditRemark(auditRemark);

        // 如果审核通过，自动设置为营业状态
        if (auditStatus == 1) {
            merchant.setBusinessStatus(1); // 营业
            log.info("商家资质审核通过，已自动设置为营业状态，merchantId={}", merchantId);
        }

        merchantMapper.updateById(merchant);

        log.info("管理员审核商家资质，merchantId={}, status={}, remark={}",
                merchantId, auditStatus == 1 ? "通过" : "拒绝", auditRemark);

        return merchant;
    }

    @Override
    public Merchant getAuditStatus(Long merchantId) {
        Merchant merchant = merchantMapper.selectById(merchantId);
        if (merchant == null) {
            throw new RuntimeException("商家不存在");
        }

        log.info("查询商家审核状态，merchantId={}, status={}", merchantId, merchant.getAuditStatus());
        return merchant;
    }

    @Override
    public Page<Merchant> getPendingAudits(int current, int size) {
        Page<Merchant> page = new Page<>(current, size);
        LambdaQueryWrapper<Merchant> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Merchant::getAuditStatus, 0) // 待审核
                .orderByAsc(Merchant::getCreateTime); // 按提交时间排序

        Page<Merchant> result = merchantMapper.selectPage(page, wrapper);

        log.info("查询待审核商家列表，current={}, size={}, total={}", current, size, result.getTotal());
        return result;
    }

    @Override
    public Page<Merchant> getAllAudits(Integer auditStatus, int current, int size) {
        Page<Merchant> page = new Page<>(current, size);
        LambdaQueryWrapper<Merchant> wrapper = new LambdaQueryWrapper<>();

        if (auditStatus != null) {
            wrapper.eq(Merchant::getAuditStatus, auditStatus);
        }

        wrapper.orderByDesc(Merchant::getCreateTime);

        Page<Merchant> result = merchantMapper.selectPage(page, wrapper);

        log.info("查询所有商家审核列表，auditStatus={}, current={}, size={}, total={}",
                auditStatus, current, size, result.getTotal());
        return result;
    }
}
