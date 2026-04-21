package com.qijun.petboard.petsystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.qijun.petboard.petsystem.common.Result;
import com.qijun.petboard.petsystem.dto.LoginRequest;
import com.qijun.petboard.petsystem.dto.LoginResponse;
import com.qijun.petboard.petsystem.entity.User;
import com.qijun.petboard.petsystem.mapper.UserMapper;
import com.qijun.petboard.petsystem.service.UserService;
import com.qijun.petboard.petsystem.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 用户服务实现类
 */
@Service
public class UserServiceImpl implements UserService {

    /**
     * 历史初始化脚本里使用过的占位 BCrypt 哈希（并非真实 admin123）。
     * 为了保证本地/演示环境可用：当检测到该占位值且用户输入 admin123 时，
     * 自动将数据库中的密码升级为真实 BCrypt 哈希。
     */
    private static final String LEGACY_PLACEHOLDER_BCRYPT =
            "$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7GAt6Z5EH";
    private static final String DEFAULT_DEMO_PASSWORD = "admin123";

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    public LoginResponse login(LoginRequest loginRequest) {
        String username = loginRequest.getUsername();
        String password = loginRequest.getPassword();
        String frontendType = loginRequest.getFrontendType(); // mobile 或 web

        // 查询用户（支持用户名、手机号、邮箱登录）
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.and(wrapper ->
                wrapper.eq(User::getUsername, username)
                        .or()
                        .eq(User::getPhone, username)
                        .or()
                        .eq(User::getEmail, username)
        );

        User user = userMapper.selectOne(queryWrapper);

        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        // 验证密码
        if (!passwordEncoder.matches(password, user.getPassword())) {
            // 兼容：占位哈希 + 统一演示密码
            if (DEFAULT_DEMO_PASSWORD.equals(password) && LEGACY_PLACEHOLDER_BCRYPT.equals(user.getPassword())) {
                user.setPassword(passwordEncoder.encode(password));
                userMapper.updateById(user);
            } else {
                throw new RuntimeException("密码错误");
            }
        }

        // 检查账户状态
        if (user.getStatus() == 0) {
            throw new RuntimeException("账户已被禁用");
        }

        // 验证前端类型和角色权限
        validateRoleByFrontendType(frontendType, user.getRole());

        // 生成 JWT Token
        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole());

        // 构建响应
        LoginResponse response = new LoginResponse();
        response.setToken(token);
        response.setUser(new LoginResponse.UserInfo(user));
        response.setFrontendType(frontendType);

        return response;
    }

    @Override
    public User register(User user) {
        // 校验用户名是否已存在
        LambdaQueryWrapper<User> usernameQuery = new LambdaQueryWrapper<>();
        usernameQuery.eq(User::getUsername, user.getUsername());
        if (userMapper.selectCount(usernameQuery) > 0) {
            throw new RuntimeException("用户名已存在");
        }

        // 校验手机号是否已存在
        if (user.getPhone() != null && !user.getPhone().isEmpty()) {
            LambdaQueryWrapper<User> phoneQuery = new LambdaQueryWrapper<>();
            phoneQuery.eq(User::getPhone, user.getPhone());
            if (userMapper.selectCount(phoneQuery) > 0) {
                throw new RuntimeException("手机号已注册");
            }
        }

        // 密码加密
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        // 设置默认值
        user.setRole(user.getRole() != null ? user.getRole() : 0); // 默认普通用户
        user.setStatus(1); // 默认正常
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());

        userMapper.insert(user);
        user.setPassword(null); // 返回时隐藏密码

        return user;
    }

    /**
     * 验证前端类型和角色的匹配关系
     * - mobile 端：普通用户 (0)、商家 (1)、管理员 (2) 都可以登录
     * - web 端：只有商家 (1)、管理员 (2) 可以登录，普通用户不能登录
     */
    private void validateRoleByFrontendType(String frontendType, Integer role) {
        if ("web".equals(frontendType)) {
            // Web 端只允许商家和管理员登录
            if (role == null || role == 0) {
                throw new RuntimeException("Web 管理端仅允许商家和管理员登录");
            }
        } else if ("mobile".equals(frontendType)) {
            // Mobile 端所有角色都可以登录
            // 不做额外限制
        } else {
            throw new RuntimeException("无效的前端类型");
        }
    }

    @Override
    public Object getUserById(Long id) {
        User user = userMapper.selectById(id);
        if (user != null) {
            // 返回时隐藏密码字段
            user.setPassword(null);
        }
        return user;
    }

    @Override
    public Boolean updateUser(Object userObj) {
        User user = (User) userObj;
        return userMapper.updateById(user) > 0;
    }

    @Override
    public Result<Void> changePassword(Long userId, String oldPassword, String newPassword) {
        // 查询用户
        User user = userMapper.selectById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }

        // 验证旧密码
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            return Result.error("旧密码错误");
        }

        // 更新密码
        user.setPassword(passwordEncoder.encode(newPassword));
        userMapper.updateById(user);

        return Result.ok();
    }
}
