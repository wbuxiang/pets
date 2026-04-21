package com.qijun.petboard.petsystem.service;

import com.qijun.petboard.petsystem.entity.ServiceItem;

import java.util.List;

/**
 * 服务项目 Service 接口
 */
public interface ServiceItemService {

    /**
     * 商家添加服务项目
     *
     * @param serviceItem 服务项目信息
     * @return 新增的服务项目（含自增ID）
     */
    ServiceItem addService(ServiceItem serviceItem);

    /**
     * 商家修改服务项目
     *
     * @param serviceItem 服务项目信息（必须包含 id）
     * @return 是否成功
     */
    boolean updateService(ServiceItem serviceItem);

    /**
     * 商家删除服务项目
     *
     * @param id         服务项目 ID
     * @param merchantId 当前操作的商家 ID（用于鉴权校验）
     * @return 是否成功
     */
    boolean deleteService(Long id, Long merchantId);

    /**
     * 商家上架/下架服务
     *
     * @param id         服务项目 ID
     * @param status     状态：0-下架，1-上架
     * @param merchantId 当前操作的商家 ID
     * @return 是否成功
     */
    boolean toggleStatus(Long id, Integer status, Long merchantId);

    /**
     * 根据商家 ID 查询所有服务项目（公开接口，供用户端展示）
     *
     * @param merchantId 商家 ID
     * @return 服务项目列表（仅返回上架的服务）
     */
    List<ServiceItem> listByMerchantId(Long merchantId);

    /**
     * 根据商家 ID 查询所有服务项目（商家端管理，包含上架和下架）
     *
     * @param merchantId 商家 ID
     * @return 服务项目列表
     */
    List<ServiceItem> listAllByMerchantId(Long merchantId);
}
