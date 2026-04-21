package com.qijun.petboard.petsystem.controller;

import com.qijun.petboard.petsystem.common.Result;
import com.qijun.petboard.petsystem.dto.LoginRequest;
import com.qijun.petboard.petsystem.dto.LoginResponse;
import com.qijun.petboard.petsystem.entity.User;
import com.qijun.petboard.petsystem.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 认证 Controller（登录 + 注册）
 */
@Tag(name = "认证接口", description = "用户登录、注册接口")
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    /**
     * 用户登录（支持用户名/手机号/邮箱 + 密码）
     */
    @Operation(summary = "用户登录", description = "支持用户名、手机号、邮箱登录，需携带 frontendType（mobile/web）")
    @PostMapping("/login")
    public Result<LoginResponse> login(@RequestBody LoginRequest loginRequest) {
        try {
            LoginResponse response = userService.login(loginRequest);
            return Result.success("登录成功", response);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 用户注册（默认角色为普通用户）
     */
    @Operation(summary = "用户注册", description = "注册新用户，默认角色为普通用户（role=0）")
    @PostMapping("/register")
    public Result<User> register(@RequestBody User user) {
        try {
            User result = userService.register(user);
            return Result.success("注册成功", result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
