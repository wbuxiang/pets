package com.qijun.petboard.petsystem.service.impl;

import com.qijun.petboard.petsystem.entity.BoardingOrder;
import com.qijun.petboard.petsystem.entity.Merchant;
import com.qijun.petboard.petsystem.entity.Pet;
import com.qijun.petboard.petsystem.mapper.BoardingOrderMapper;
import com.qijun.petboard.petsystem.mapper.MerchantMapper;
import com.qijun.petboard.petsystem.mapper.PetMapper;
import com.qijun.petboard.petsystem.service.AgreementService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

/**
 * 电子协议服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AgreementServiceImpl implements AgreementService {

    private final BoardingOrderMapper orderMapper;
    private final PetMapper petMapper;
    private final MerchantMapper merchantMapper;

    @Override
    public String generateAgreement(Long orderId) {
        BoardingOrder order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }

        Pet pet = petMapper.selectById(order.getPetId());
        Merchant merchant = merchantMapper.selectById(order.getMerchantId());

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy年MM月dd日");

        // 生成协议文本
        StringBuilder agreement = new StringBuilder();
        agreement.append("========== 宠物寄养服务协议 ==========\n\n");
        agreement.append("协议编号：AGR-").append(order.getOrderNo()).append("\n");
        agreement.append("签署日期：").append(LocalDateTime.now().format(formatter)).append("\n\n");

        agreement.append("【甲方（宠物主）信息】\n");
        agreement.append("用户ID：").append(order.getUserId()).append("\n\n");

        agreement.append("【乙方（寄养服务方）信息】\n");
        agreement.append("商家名称：").append(merchant.getShopName()).append("\n");
        agreement.append("联系电话：").append(merchant.getPhone()).append("\n");
        agreement.append("店铺地址：").append(merchant.getAddress()).append("\n\n");

        agreement.append("【宠物信息】\n");
        agreement.append("宠物名称：").append(pet.getName()).append("\n");
        agreement.append("宠物类型：").append(pet.getType() == 1 ? "猫" : (pet.getType() == 2 ? "狗" : "其他")).append("\n");
        agreement.append("品种：").append(pet.getBreed()).append("\n");
        agreement.append("年龄：").append(pet.getAge()).append("岁\n\n");

        agreement.append("【寄养服务详情】\n");
        agreement.append("订单编号：").append(order.getOrderNo()).append("\n");
        agreement.append("寄养开始时间：").append(order.getStartTime().format(formatter)).append("\n");
        agreement.append("寄养结束时间：").append(order.getEndTime().format(formatter)).append("\n");
        agreement.append("服务费用：¥").append(order.getTotalPrice()).append("元\n\n");

        agreement.append("【服务内容】\n");
        agreement.append("1. 基础服务：每日三餐喂养、充足饮水、环境清洁\n");
        agreement.append("2. 健康检测：每日体温、精神状态、粪便状态监测\n");
        agreement.append("3. 信息反馈：每日通过系统推送宠物状态\n\n");

        agreement.append("【双方权利与义务】\n");
        agreement.append("甲方义务：\n");
        agreement.append("1. 如实告知宠物健康状况、性格特点、饮食习惯\n");
        agreement.append("2. 按时支付寄养费用\n");
        agreement.append("3. 按时接回宠物\n\n");

        agreement.append("乙方义务：\n");
        agreement.append("1. 提供安全、卫生的寄养环境\n");
        agreement.append("2. 按时喂养、定期健康检测\n");
        agreement.append("3. 发现异常立即通知甲方并采取必要措施\n\n");

        agreement.append("【免责声明】\n");
        agreement.append("1. 如甲方未如实告知宠物疾病史，导致宠物健康受损，乙方不承担责任\n");
        agreement.append("2. 因不可抗力因素造成的损失，双方协商解决\n\n");

        agreement.append("【违约责任】\n");
        agreement.append("1. 甲方逾期接回宠物，按日加收20%寄养费\n");
        agreement.append("2. 乙方未按约定提供服务，甲方有权要求退款\n\n");

        agreement.append("========================================\n");
        agreement.append("本协议自双方签署之日起生效\n");

        String agreementText = agreement.toString();
        log.info("生成电子协议成功，orderId={}", orderId);

        return agreementText;
    }

    @Override
    @Transactional
    public void signAgreement(Long orderId, Long userId, String signature) {
        BoardingOrder order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }

        if (!order.getUserId().equals(userId)) {
            throw new RuntimeException("无权签署该订单协议");
        }

        if (order.getAgreementSigned() == 1) {
            throw new RuntimeException("该订单协议已签署");
        }

        // 更新订单状态：协议已签署
        order.setAgreementSigned(1);
        orderMapper.updateById(order);

        log.info("用户签署协议成功，orderId={}, userId={}, signature={}", orderId, userId, signature);
    }

    @Override
    public Map<String, Object> getAgreementStatus(Long orderId) {
        BoardingOrder order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }

        Map<String, Object> status = new HashMap<>();
        status.put("orderId", orderId);
        status.put("agreementSigned", order.getAgreementSigned() == 1);
        status.put("insurancePurchased", order.getInsurancePurchased() == 1);

        log.info("查询协议签署状态，orderId={}, signed={}", orderId, order.getAgreementSigned());

        return status;
    }

    @Override
    public boolean isAgreementSigned(Long orderId) {
        BoardingOrder order = orderMapper.selectById(orderId);
        return order != null && order.getAgreementSigned() == 1;
    }
}
