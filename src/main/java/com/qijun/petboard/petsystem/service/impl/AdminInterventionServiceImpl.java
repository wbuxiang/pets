package com.qijun.petboard.petsystem.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.qijun.petboard.petsystem.entity.BoardingOrder;
import com.qijun.petboard.petsystem.entity.EmergencyWorkOrder;
import com.qijun.petboard.petsystem.entity.Merchant;
import com.qijun.petboard.petsystem.mapper.BoardingOrderMapper;
import com.qijun.petboard.petsystem.mapper.EmergencyWorkOrderMapper;
import com.qijun.petboard.petsystem.mapper.MerchantMapper;
import com.qijun.petboard.petsystem.service.AdminInterventionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/**
 * 管理员深度介入工具服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AdminInterventionServiceImpl implements AdminInterventionService {

    private final MerchantMapper merchantMapper;
    private final EmergencyWorkOrderMapper workOrderMapper;
    private final BoardingOrderMapper orderMapper;

    @Override
    @Transactional
    public Map<String, Object> issueRectificationNotice(Long merchantId, String reason, String deadline) {
        Merchant merchant = merchantMapper.selectById(merchantId);
        if (merchant == null) {
            throw new RuntimeException("商家不存在");
        }

        // 创建整改工单
        EmergencyWorkOrder workOrder = new EmergencyWorkOrder();
        workOrder.setWorkOrderType(5); // 5-整改通知
        workOrder.setOrderId(null);
        workOrder.setMerchantId(merchantId);
        workOrder.setUserId(0L); // 系统创建
        workOrder.setDescription("整改通知：" + reason + "，期限：" + deadline);
        workOrder.setStatus(0); // 待处理
        workOrderMapper.insert(workOrder);

        Map<String, Object> result = new HashMap<>();
        result.put("workOrderId", workOrder.getId());
        result.put("merchantId", merchantId);
        result.put("reason", reason);
        result.put("deadline", deadline);
        result.put("createTime", LocalDateTime.now());

        log.info("下发整改通知成功，merchantId={}, reason={}, deadline={}", merchantId, reason, deadline);
        return result;
    }

    @Override
    @Transactional
    public Map<String, Object> suspendMerchant(Long merchantId, String reason) {
        Merchant merchant = merchantMapper.selectById(merchantId);
        if (merchant == null) {
            throw new RuntimeException("商家不存在");
        }

        // 暂停商家营业
        merchant.setBusinessStatus(0); // 停业
        merchant.setAuditRemark("暂停营业：" + reason);
        merchantMapper.updateById(merchant);

        // 创建暂停工单
        EmergencyWorkOrder workOrder = new EmergencyWorkOrder();
        workOrder.setWorkOrderType(6); // 6-暂停服务
        workOrder.setMerchantId(merchantId);
        workOrder.setUserId(0L);
        workOrder.setDescription("暂停服务：" + reason);
        workOrder.setStatus(1); // 处理中
        workOrderMapper.insert(workOrder);

        Map<String, Object> result = new HashMap<>();
        result.put("merchantId", merchantId);
        result.put("businessStatus", 0);
        result.put("reason", reason);
        result.put("suspendTime", LocalDateTime.now());

        log.warn("⚠️ 商家服务已暂停，merchantId={}, reason={}", merchantId, reason);
        return result;
    }

    @Override
    @Transactional
    public Map<String, Object> resumeMerchant(Long merchantId) {
        Merchant merchant = merchantMapper.selectById(merchantId);
        if (merchant == null) {
            throw new RuntimeException("商家不存在");
        }

        // 恢复商家营业
        merchant.setBusinessStatus(1); // 营业
        merchant.setAuditRemark(null);
        merchantMapper.updateById(merchant);

        Map<String, Object> result = new HashMap<>();
        result.put("merchantId", merchantId);
        result.put("businessStatus", 1);
        result.put("resumeTime", LocalDateTime.now());

        log.info("✅ 商家服务已恢复，merchantId={}", merchantId);
        return result;
    }

    @Override
    @Transactional
    public Map<String, Object> coordinateMedicalTreatment(Long orderId, String hospitalName, String medicalRecord, BigDecimal cost) {
        BoardingOrder order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }

        // 创建送医工单
        EmergencyWorkOrder workOrder = new EmergencyWorkOrder();
        workOrder.setWorkOrderType(7); // 7-协调送医
        workOrder.setOrderId(orderId);
        workOrder.setMerchantId(order.getMerchantId());
        workOrder.setUserId(order.getUserId());
        workOrder.setDescription("送医记录：医院=" + hospitalName + "，病历=" + medicalRecord + "，费用=" + cost);
        workOrder.setStatus(1); // 处理中
        workOrderMapper.insert(workOrder);

        Map<String, Object> result = new HashMap<>();
        result.put("workOrderId", workOrder.getId());
        result.put("orderId", orderId);
        result.put("hospitalName", hospitalName);
        result.put("medicalRecord", medicalRecord);
        result.put("cost", cost);
        result.put("createTime", LocalDateTime.now());

        log.info("协调送医成功，orderId={}, hospital={}, cost={}", orderId, hospitalName, cost);
        return result;
    }

    @Override
    public Page<Map<String, Object>> getMerchantViolationRecords(Long merchantId, int current, int size) {
        Page<EmergencyWorkOrder> page = new Page<>(current, size);

        // 查询该商家的所有违规工单
        com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<EmergencyWorkOrder> wrapper =
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<>();
        wrapper.eq(EmergencyWorkOrder::getMerchantId, merchantId)
                .in(EmergencyWorkOrder::getWorkOrderType, Arrays.asList(5, 6, 7)) // 整改、暂停、送医
                .orderByDesc(EmergencyWorkOrder::getCreateTime);

        Page<EmergencyWorkOrder> workOrderPage = workOrderMapper.selectPage(page, wrapper);

        // 转换为Map格式
        Page<Map<String, Object>> resultPage = new Page<>(current, size);
        resultPage.setTotal(workOrderPage.getTotal());
        resultPage.setRecords(new ArrayList<>());

        for (EmergencyWorkOrder workOrder : workOrderPage.getRecords()) {
            Map<String, Object> record = new HashMap<>();
            record.put("workOrderId", workOrder.getId());
            record.put("type", workOrder.getWorkOrderType());
            record.put("description", workOrder.getDescription());
            record.put("status", workOrder.getStatus());
            record.put("createTime", workOrder.getCreateTime());

            resultPage.getRecords().add(record);
        }

        log.info("查询商家违规记录，merchantId={}, total={}", merchantId, resultPage.getTotal());
        return resultPage;
    }
}
