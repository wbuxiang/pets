package com.qijun.petboard.petsystem.controller;

import com.qijun.petboard.petsystem.common.Result;
import com.qijun.petboard.petsystem.entity.User;
import com.qijun.petboard.petsystem.service.UserService;
import com.qijun.petboard.petsystem.util.JwtUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 用户个人信息管理控制器
 */
@Tag(name = "用户端-个人信息")
@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final JwtUtil jwtUtil;

    @Operation(summary = "获取个人信息")
    @GetMapping("/profile")
    public Result<User> getProfile(HttpServletRequest request) {
        Long userId = jwtUtil.getUserIdFromRequest(request);
        Object userObj = userService.getUserById(userId);
        if (userObj == null) {
            return Result.error("用户不存在");
        }
        return Result.ok((User) userObj);
    }

    @Operation(summary = "更新个人信息")
    @PutMapping("/profile")
    public Result<Void> updateProfile(@RequestBody User user, HttpServletRequest request) {
        Long userId = jwtUtil.getUserIdFromRequest(request);
        user.setId(userId);
        // 不允许修改角色和状态
        user.setRole(null);
        user.setStatus(null);
        user.setPassword(null); // 不允许通过此接口修改密码
        Boolean success = userService.updateUser(user);
        return success ? Result.ok() : Result.error("更新失败");
    }

    @Operation(summary = "修改密码")
    @PutMapping("/password")
    public Result<Void> changePassword(@RequestBody ChangePasswordRequest request, HttpServletRequest httpRequest) {
        Long userId = jwtUtil.getUserIdFromRequest(httpRequest);
        return userService.changePassword(userId, request.getOldPassword(), request.getNewPassword());
    }

    @Data
    public static class ChangePasswordRequest {
        private String oldPassword;
        private String newPassword;
    }
}
