package com.example.lt.utils;

import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.util.UUID;

public class FileTools {
    // 存放路径（改成你自己本地路径）
    public static final String LOCAL_PATH = "D:/upload/avatar/";
    // 访问前缀（后端映射地址）
    public static final String IMG_PREFIX = "D:/upload/avatar/";

    /**
     * 保存图片，返回访问 URL
     */
    public static String saveImage(MultipartFile file) throws Exception {
        // 1. 创建文件夹
        File folder = new File(LOCAL_PATH);
        if (!folder.exists()) {
            folder.mkdirs();
        }
        // 2. 后缀名
        String original = file.getOriginalFilename();
        String suffix = original.substring(original.lastIndexOf("."));
        // 3. 随机文件名，防止重名
        String fileName = UUID.randomUUID() + suffix;
        // 4. 保存文件
        file.transferTo(new File(LOCAL_PATH + fileName));
        // 5. 返回可访问路径
        return IMG_PREFIX + fileName;
    }}