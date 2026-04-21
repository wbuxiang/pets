package com.qijun.petboard.petsystem.dto;

import lombok.Data;

/**
 * 登录响应 DTO
 */
@Data
public class LoginResponse {

    /**
     * JWT Token
     */
    private String token;

    /**
     * 用户信息
     */
    private UserInfo user;

    /**
     * 前端类型（用于判断显示哪个界面）
     */
    private String frontendType;

    /**
     * 用户信息类
     */
    @Data
    public static class UserInfo {
        private Long id;
        private String username;
        private String phone;
        private String email;
        private String avatar;
        private Integer role;
        private String roleName;

        public UserInfo(com.qijun.petboard.petsystem.entity.User user) {
            this.id = user.getId();
            this.username = user.getUsername();
            this.phone = user.getPhone();
            this.email = user.getEmail();
            this.avatar = user.getAvatar();
            this.role = user.getRole();

            // 设置角色名称
            switch (user.getRole()) {
                case 0:
                    this.roleName = "普通用户";
                    break;
                case 1:
                    this.roleName = "商家";
                    break;
                case 2:
                    this.roleName = "管理员";
                    break;
                default:
                    this.roleName = "未知";
            }
        }
    }
}
