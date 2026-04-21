package com.qijun.petboard.petsystem.service;

import com.qijun.petboard.petsystem.common.Result;
import com.qijun.petboard.petsystem.dto.LoginRequest;
import com.qijun.petboard.petsystem.dto.LoginResponse;
import com.qijun.petboard.petsystem.entity.User;

/**
 * 用户服务接口
 */
public interface UserService {

    /**
     * 用户登录（支持不同前端类型）
     *
     * @param loginRequest 登录请求（包含用户名、密码、前端类型）
     * @return 登录响应（包含 Token 和用户信息）
     * @throws RuntimeException 登录失败时抛出异常
     */
    LoginResponse login(LoginRequest loginRequest);

    /**
     * 用户注册
     *
     * @param user 用户信息（username/password/phone/email/role）
     * @return 注册成功的用户信息（不含密码）
     */
    User register(User user);

    /**
     * 根据 ID 查询用户
     *
     * @param id 用户 ID
     * @return 用户信息（不包含密码字段）
     */
    Object getUserById(Long id);

    /**
     * 更新用户信息
     *
     * @param user 用户信息
     * @return 是否成功
     */
    Boolean updateUser(Object user);

    /**
     * 修改密码
     *
     * @param userId      用户ID
     * @param oldPassword 旧密码
     * @param newPassword 新密码
     * @return 操作结果
     */
    Result<Void> changePassword(Long userId, String oldPassword, String newPassword);
}
