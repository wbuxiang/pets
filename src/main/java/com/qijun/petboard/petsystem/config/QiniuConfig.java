package com.qijun.petboard.petsystem.config;

import com.qiniu.storage.BucketManager;
import com.qiniu.storage.UploadManager;
import com.qiniu.util.Auth;
import lombok.Data;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 七牛云配置类
 * 使用 @ConditionalOnProperty 控制是否启用七牛云存储
 * 如果 qiniu.enabled=true 则启用，否则使用本地存储
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "qiniu")
@ConditionalOnProperty(name = "qiniu.enabled", havingValue = "true")
public class QiniuConfig {

    /**
     * 七牛云 Access Key
     */
    private String accessKey;

    /**
     * 七牛云 Secret Key
     */
    private String secretKey;

    /**
     * 七牛云存储空间名称
     */
    private String bucket;

    /**
     * 七牛云 CDN 域名（用于访问上传的文件）
     */
    private String domain;

    /**
     * 存储区域（z0-华东，z1-华北，z2-华南，na0-北美，as0-东南亚）
     */
    private String region = "z0";

    /**
     * 创建七牛云认证对象
     */
    @Bean
    public Auth qiniuAuth() {
        return Auth.create(accessKey, secretKey);
    }

    /**
     * 创建七牛云上传管理器
     */
    @Bean
    public UploadManager uploadManager() {
        com.qiniu.storage.Configuration config = new com.qiniu.storage.Configuration(
                getRegionConfig()
        );
        return new UploadManager(config);
    }

    /**
     * 创建七牛云存储空间管理器
     */
    @Bean
    public BucketManager bucketManager() {
        com.qiniu.storage.Configuration config = new com.qiniu.storage.Configuration(
                getRegionConfig()
        );
        return new BucketManager(qiniuAuth(), config);
    }

    /**
     * 根据配置返回存储区域
     */
    private com.qiniu.storage.Region getRegionConfig() {
        return switch (region) {
            case "z0" -> com.qiniu.storage.Region.region0();  // 华东
            case "z1" -> com.qiniu.storage.Region.region1();  // 华北
            case "z2" -> com.qiniu.storage.Region.region2();  // 华南
            case "na0" -> com.qiniu.storage.Region.regionNa0(); // 北美
            case "as0" -> com.qiniu.storage.Region.regionAs0(); // 东南亚
            default -> com.qiniu.storage.Region.region0();
        };
    }
}
