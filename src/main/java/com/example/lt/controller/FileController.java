package com.example.lt.controller;

import com.example.lt.common.Result;
import com.example.lt.utils.AliOssTools;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
@RestController
@RequestMapping("/file")
public class FileController {
    @Autowired
    private AliOssTools aliOssUtil;
    // 头像上传接口
    @PostMapping("/uploadAvatar")
    public Result uploadAvatar(@RequestParam("file") MultipartFile file) {
        try {
            String url = aliOssUtil.upload(file);
            return Result.success(url);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("图片上传失败");
        }
    }
}