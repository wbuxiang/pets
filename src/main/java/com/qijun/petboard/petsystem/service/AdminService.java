package com.qijun.petboard.petsystem.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.qijun.petboard.petsystem.entity.Merchant;
import com.qijun.petboard.petsystem.entity.User;
import com.qijun.petboard.petsystem.vo.DashboardVO;

/**
 * 管理员 Service 接口
 */
public interface AdminService {

    /**
     * 分页查询所有用户（支持按手机号/角色筛选）
     *
     * @param phone    手机号（可选模糊查询）
     * @param role     角色（可选精确筛选）
     * @param pageNum  页码
     * @param pageSize 每页条数
     * @return 分页结果
     */
    IPage<User> listUsers(String phone, Integer role, int pageNum, int pageSize);

    /**
     * 封禁/解封用户
     *
     * @param userId 用户ID
     * @param status 目标状态：0-禁用，1-正常
     * @return 是否成功
     */
    boolean toggleUserStatus(Long userId, Integer status);

    /**
     * 查询待审核商家列表
     *
     * @param pageNum  页码
     * @param pageSize 每页条数
     * @return 分页结果（auditStatus=0）
     */
    IPage<Merchant> listPendingMerchants(int pageNum, int pageSize);

    /**
     * 审核商家（通过/驳回）
     *
     * @param merchantId  商家ID
     * @param auditStatus 审核结果：1-通过，2-驳回
     * @param auditRemark 审核备注
     * @return 是否成功
     */
    boolean auditMerchant(Long merchantId, Integer auditStatus, String auditRemark);

    /**
     * 获取数据看板统计信息
     *
     * @return 看板数据（用户总数、商家总数、订单总数、今日新增、近7天趋势）
     */
    DashboardVO getDashboardStats();
}
