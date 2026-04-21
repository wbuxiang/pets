package com.qijun.petboard.petsystem.dto;

import lombok.Data;

/**
 * 用户登录请求 DTO（区分前端类型）
 */
@Data
public class LoginRequest {

    /**
     * 用户名/手机号/邮箱
     */
    private String username;

    /**
     * 密码
     */
    private String password;

    /**
     * 前端类型：mobile-移动端，web-后台管理端
     */
    private String frontendType;
}
