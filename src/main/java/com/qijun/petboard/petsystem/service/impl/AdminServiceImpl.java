package com.qijun.petboard.petsystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.qijun.petboard.petsystem.entity.BoardingOrder;
import com.qijun.petboard.petsystem.entity.Merchant;
import com.qijun.petboard.petsystem.entity.User;
import com.qijun.petboard.petsystem.mapper.MerchantMapper;
import com.qijun.petboard.petsystem.mapper.OrderMapper;
import com.qijun.petboard.petsystem.mapper.UserMapper;
import com.qijun.petboard.petsystem.service.AdminService;
import com.qijun.petboard.petsystem.vo.DashboardVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 管理员 Service 实现类
 */
@Slf4j
@Service
public class AdminServiceImpl implements AdminService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private MerchantMapper merchantMapper;

    @Autowired
    private OrderMapper orderMapper;

    @Override
    public IPage<User> listUsers(String phone, Integer role, int pageNum, int pageSize) {
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.like(phone != null && !phone.isEmpty(), User::getPhone, phone)
                .eq(role != null, User::getRole, role)
                .orderByDesc(User::getCreateTime);
        log.debug("管理员查询用户列表，手机号筛选: {}，角色筛选: {}，页码: {}", phone, role, pageNum);
        return userMapper.selectPage(new Page<>(pageNum, pageSize), queryWrapper);
    }

    @Override
    public boolean toggleUserStatus(Long userId, Integer status) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在，ID: " + userId);
        }

        LambdaUpdateWrapper<User> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(User::getId, userId)
                .set(User::getStatus, status)
                .set(User::getUpdateTime, LocalDateTime.now());
        boolean success = userMapper.update(null, updateWrapper) > 0;

        if (success) {
            String action = status == 0 ? "封禁" : "解封";
            log.info("管理员 {} 用户 [{}]，用户名: {}", action, userId, user.getUsername());
        }
        return success;
    }

    @Override
    public IPage<Merchant> listPendingMerchants(int pageNum, int pageSize) {
        LambdaQueryWrapper<Merchant> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Merchant::getAuditStatus, 0)
                .orderByAsc(Merchant::getCreateTime);
        log.debug("查询待审核商家列表，页码: {}", pageNum);
        return merchantMapper.selectPage(new Page<>(pageNum, pageSize), queryWrapper);
    }

    @Override
    public boolean auditMerchant(Long merchantId, Integer auditStatus, String auditRemark) {
        Merchant merchant = merchantMapper.selectById(merchantId);
        if (merchant == null) {
            throw new RuntimeException("商家不存在，ID: " + merchantId);
        }

        LambdaUpdateWrapper<Merchant> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Merchant::getId, merchantId)
                .set(Merchant::getAuditStatus, auditStatus)
                .set(Merchant::getAuditRemark, auditRemark)
                .set(Merchant::getUpdateTime, LocalDateTime.now());
        boolean success = merchantMapper.update(null, updateWrapper) > 0;

        if (success) {
            String action = auditStatus == 1 ? "通过" : "驳回";
            log.info("管理员审核商家 [{}] {}，店铺: {}，备注: {}",
                    merchantId, action, merchant.getShopName(), auditRemark);
        }
        return success;
    }

    @Override
    public DashboardVO getDashboardStats() {
        DashboardVO dashboard = new DashboardVO();

        // 用户总数
        dashboard.setUserCount(userMapper.selectCount(null));

        // 商家总数
        dashboard.setMerchantCount(merchantMapper.selectCount(null));

        // 订单总数
        dashboard.setOrderCount(orderMapper.selectCount(null));

        // 今日新增订单
        LocalDate today = LocalDate.now();
        LocalDateTime startOfDay = LocalDateTime.of(today, LocalTime.MIN);
        LocalDateTime endOfDay = LocalDateTime.of(today, LocalTime.MAX);

        LambdaQueryWrapper<BoardingOrder> todayWrapper = new LambdaQueryWrapper<>();
        todayWrapper.between(BoardingOrder::getCreateTime, startOfDay, endOfDay);
        dashboard.setTodayNewOrders(orderMapper.selectCount(todayWrapper));

        // 近7天订单趋势
        List<Map<String, Object>> trend = new ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            LocalDate date = today.minusDays(i);
            LocalDateTime dayStart = LocalDateTime.of(date, LocalTime.MIN);
            LocalDateTime dayEnd = LocalDateTime.of(date, LocalTime.MAX);

            LambdaQueryWrapper<BoardingOrder> dayWrapper = new LambdaQueryWrapper<>();
            dayWrapper.between(BoardingOrder::getCreateTime, dayStart, dayEnd);
            Long count = orderMapper.selectCount(dayWrapper);

            Map<String, Object> dayData = new HashMap<>();
            dayData.put("date", date.toString());
            dayData.put("count", count);
            trend.add(dayData);
        }
        dashboard.setOrderTrend7Days(trend);

        log.debug("管理员获取数据看板统计信息");
        return dashboard;
    }
}
