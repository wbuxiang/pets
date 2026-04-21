package com.qijun.petboard.petsystem.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

/**
 * Spring Security 配置类
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

    @Autowired
    private JwtAuthFilter jwtAuthFilter;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // 禁用 CSRF（前后端分离项目使用 JWT）
                .csrf(csrf -> csrf.disable())
                // 启用 CORS
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                // 无状态 Session
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // 路由权限配置
                .authorizeHttpRequests(auth -> auth
                        // 公开接口：登录、注册
                        .requestMatchers("/api/auth/login", "/api/auth/register").permitAll()
                        // 公开接口：查询商家服务列表（供用户端展示）
                        .requestMatchers(HttpMethod.GET, "/api/service/merchant/**").permitAll()
                        // 公开接口：查询商家评价列表（供用户端展示）
                        .requestMatchers(HttpMethod.GET, "/api/review/merchant/**").permitAll()
                        // Swagger / OpenAPI 文档
                        .requestMatchers(
                                "/swagger-ui/**", "/swagger-ui.html",
                                "/v3/api-docs/**", "/api-docs/**",
                                "/swagger-resources/**", "/webjars/**",
                                "/doc.html"
                        ).permitAll()
                        // Druid 监控
                        .requestMatchers("/druid/**").permitAll()
                        // Actuator
                        .requestMatchers("/actuator/**").permitAll()
                        // 上传文件公开访问
                        .requestMatchers("/uploads/**").permitAll()
                        // 文件上传接口（需认证）
                        // 商家服务管理：仅 role=1（商家）和 role=2（管理员）可操作
                        .requestMatchers(HttpMethod.POST, "/api/service/**").hasAnyRole("MERCHANT", "ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/service/**").hasAnyRole("MERCHANT", "ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/service/**").hasAnyRole("MERCHANT", "ADMIN")
                        // 订单模块：商家操作（接单/拒单/完成/商家订单列表）需要商家角色
                        .requestMatchers(HttpMethod.PUT, "/api/order/accept/**").hasAnyRole("MERCHANT", "ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/order/reject/**").hasAnyRole("MERCHANT", "ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/order/complete/**").hasAnyRole("MERCHANT", "ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/order/merchant").hasAnyRole("MERCHANT", "ADMIN")
                        // 管理员模块：仅 role=2（管理员）可访问
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")
                        // 其余接口需要认证
                        .anyRequest().authenticated()
                )
                // 在 UsernamePasswordAuthenticationFilter 之前添加 JWT 过滤器
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /**
     * 跨域配置（前后端分离）
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(List.of("*"));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setExposedHeaders(List.of("Authorization"));
        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
