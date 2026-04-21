package com.qijun.petboard.petsystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.qijun.petboard.petsystem.entity.BathingRecord;
import com.qijun.petboard.petsystem.entity.BoardingOrder;
import com.qijun.petboard.petsystem.mapper.BathingRecordMapper;
import com.qijun.petboard.petsystem.mapper.BoardingOrderMapper;
import com.qijun.petboard.petsystem.service.BathingRecordService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 增值服务记录服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BathingRecordServiceImpl implements BathingRecordService {

    private final BathingRecordMapper bathingRecordMapper;
    private final BoardingOrderMapper orderMapper;

    @Override
    public BathingRecord createServiceRecord(BathingRecord record) {
        // 验证订单是否存在且进行中
        BoardingOrder order = orderMapper.selectById(record.getOrderId());
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (order.getStatus() != 2) {
            throw new RuntimeException("只能为进行中的订单添加服务记录");
        }

        record.setServiceTime(LocalDateTime.now());
        bathingRecordMapper.insert(record);
        log.info("创建增值服务记录成功，recordId={}, orderId={}, serviceType={}", record.getId(), record.getOrderId(), record.getServiceType());
        return record;
    }

    @Override
    public List<BathingRecord> getOrderServiceRecords(Long orderId) {
        LambdaQueryWrapper<BathingRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BathingRecord::getOrderId, orderId)
                .orderByDesc(BathingRecord::getServiceTime);
        return bathingRecordMapper.selectList(wrapper);
    }

    @Override
    public BathingRecord getServiceRecordById(Long recordId) {
        BathingRecord record = bathingRecordMapper.selectById(recordId);
        if (record == null) {
            throw new RuntimeException("增值服务记录不存在");
        }
        return record;
    }
}
