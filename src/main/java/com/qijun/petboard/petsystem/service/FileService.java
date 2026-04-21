package com.qijun.petboard.petsystem.service;

import org.springframework.web.multipart.MultipartFile;

/**
 * 文件上传 Service 接口
 */
public interface FileService {

    /**
     * 上传图片文件
     *
     * @param file   上传的文件
     * @param folder 子目录名（如 pet、board、avatar）
     * @return 文件的访问 URL
     */
    String uploadImage(MultipartFile file, String folder);

    /**
     * 删除图片文件
     *
     * @param fileUrl 文件 URL
     * @return 是否成功
     */
    boolean deleteImage(String fileUrl);
}
