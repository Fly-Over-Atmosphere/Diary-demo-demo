package com.diary.controller;

import com.diary.entity.Result;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.util.UUID;

@RestController
@RequestMapping("/upload")
public class UploadController {

    // 本地文件存储路径（可自行修改）
    @Value("${upload.path:D:/upload/}")
    private String uploadPath;

    // 本地访问前缀（生产环境替换为域名/OSS地址）
    @Value("${upload.access-url:http://localhost:8080/upload/}")
    private String accessUrl;

    // 4.1 文件上传接口
    @PostMapping
    public Result<String> upload(@RequestParam("file") MultipartFile file) throws Exception {
        // 校验文件是否为空
        if (file.isEmpty()) {
            return Result.error("上传文件不能为空");
        }

        // 生成唯一文件名，防止重名
        String originalFilename = file.getOriginalFilename();
        String suffix = originalFilename.substring(originalFilename.lastIndexOf("."));
        String newFileName = UUID.randomUUID().toString() + suffix;

        // 创建存储目录
        File dir = new File(uploadPath);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        // 保存文件到本地
        File targetFile = new File(dir, newFileName);
        file.transferTo(targetFile);

        // 拼接可访问的url返回（完全对齐接口文档响应格式）
        String fileUrl = accessUrl + newFileName;
        return Result.success(fileUrl);
    }
}