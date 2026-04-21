package com.qijun.petboard.petsystem.service;

import java.util.Map;

/**
 * 电子协议服务接口
 */
public interface AgreementService {

    /**
     * 生成电子寄养协议
     *
     * @param orderId 订单ID
     * @return 协议内容
     */
    String generateAgreement(Long orderId);

    /**
     * 用户签署协议
     *
     * @param orderId   订单ID
     * @param userId    用户ID
     * @param signature 电子签名
     */
    void signAgreement(Long orderId, Long userId, String signature);

    /**
     * 查询协议签署状态
     *
     * @param orderId 订单ID
     * @return 协议信息
     */
    Map<String, Object> getAgreementStatus(Long orderId);

    /**
     * 验证协议是否已签署
     *
     * @param orderId 订单ID
     * @return 是否已签署
     */
    boolean isAgreementSigned(Long orderId);
}
