package com.qijun.petboard.petsystem.service.impl;

import com.qijun.petboard.petsystem.service.FileService;
import com.qiniu.http.Response;
import com.qiniu.storage.BucketManager;
import com.qiniu.storage.UploadManager;
import com.qiniu.util.Auth;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

/**
 * 文件上传 Service 实现类
 * 支持两种存储方式：
 * 1. 七牛云 OSS（当 qiniu.enabled=true 时启用）
 * 2. 本地存储（默认）
 */
@Slf4j
@Service
public class FileServiceImpl implements FileService {

    @Value("${file.upload.path:./uploads}")
    private String uploadPath;

    @Value("${file.access.url:http://localhost:8080/uploads}")
    private String accessUrl;

    // 七牛云相关依赖（可选注入）
    @Autowired(required = false)
    private UploadManager uploadManager;

    @Autowired(required = false)
    private BucketManager bucketManager;

    @Autowired(required = false)
    private Auth auth;

    @Value("${qiniu.bucket:}")
    private String bucket;

    @Value("${qiniu.domain:}")
    private String qiniuDomain;

    @Override
    public String uploadImage(MultipartFile file, String folder) {
        if (file.isEmpty()) {
            throw new RuntimeException("上传文件不能为空");
        }

        // 校验文件类型
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new RuntimeException("仅支持上传图片文件");
        }

        // 生成文件名：UUID + 扩展名
        String originalFilename = file.getOriginalFilename();
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        String newFilename = folder + "/" + UUID.randomUUID().toString().replace("-", "") + extension;

        // 判断是否启用七牛云
        if (uploadManager != null && auth != null && bucket != null && !bucket.isEmpty()) {
            return uploadToQiniu(file, newFilename);
        } else {
            return uploadToLocal(file, newFilename, folder);
        }
    }

    /**
     * 上传到七牛云
     */
    private String uploadToQiniu(MultipartFile file, String key) {
        try {
            // 生成上传凭证
            String upToken = auth.uploadToken(bucket);

            // 上传文件
            Response response = uploadManager.put(file.getInputStream(), key, upToken, null, null);

            // 检查上传结果
            if (response.isOK()) {
                log.info("七牛云上传成功，key={}", key);
                // 返回访问URL
                return qiniuDomain + "/" + key;
            } else {
                log.error("七牛云上传失败，response={}", response);
                throw new RuntimeException("七牛云上传失败：" + response.getInfo());
            }
        } catch (IOException e) {
            log.error("七牛云上传异常：{}", e.getMessage(), e);
            throw new RuntimeException("七牛云上传失败：" + e.getMessage());
        }
    }

    /**
     * 上传到本地
     */
    private String uploadToLocal(MultipartFile file, String newFilename, String folder) {
        // 构建完整路径
        String folderPath = uploadPath + File.separator + folder;
        File folderDir = new File(folderPath);
        if (!folderDir.exists()) {
            folderDir.mkdirs();
        }

        String fullPath = folderPath + File.separator + newFilename;
        Path path = Paths.get(fullPath);

        try {
            // 保存文件
            Files.write(path, file.getBytes());
            log.info("本地上传成功，路径: {}", fullPath);

            // 返回访问 URL
            return accessUrl + "/" + folder + "/" + newFilename;
        } catch (IOException e) {
            log.error("本地上传失败：{}", e.getMessage(), e);
            throw new RuntimeException("本地上传失败：" + e.getMessage());
        }
    }

    @Override
    public boolean deleteImage(String fileUrl) {
        if (fileUrl == null || fileUrl.isEmpty()) {
            return false;
        }

        try {
            // 判断是七牛云还是本地存储
            if (fileUrl.startsWith(qiniuDomain)) {
                return deleteFromQiniu(fileUrl);
            } else {
                return deleteFromLocal(fileUrl);
            }
        } catch (Exception e) {
            log.error("文件删除失败：{}", e.getMessage(), e);
            return false;
        }
    }

    /**
     * 从七牛云删除文件
     */
    private boolean deleteFromQiniu(String fileUrl) {
        try {
            // 从 URL 中提取 key
            String key = fileUrl.replace(qiniuDomain + "/", "");

            Response response = bucketManager.delete(bucket, key);
            if (response.isOK()) {
                log.info("七牛云文件删除成功，key={}", key);
                return true;
            } else {
                log.error("七牛云文件删除失败，response={}", response);
                return false;
            }
        } catch (Exception e) {
            log.error("七牛云文件删除异常：{}", e.getMessage(), e);
            return false;
        }
    }

    /**
     * 从本地删除文件
     */
    private boolean deleteFromLocal(String fileUrl) {
        try {
            // 从 URL 中提取相对路径
            String relativePath = fileUrl.replace(accessUrl, "");
            Path filePath = Paths.get(uploadPath + relativePath);
            Files.deleteIfExists(filePath);
            log.info("本地文件删除成功: {}", fileUrl);
            return true;
        } catch (IOException e) {
            log.error("本地文件删除失败：{}", e.getMessage(), e);
            return false;
        }
    }
}
