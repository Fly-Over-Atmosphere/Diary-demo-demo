package com.diary.controller;

import com.diary.entity.Result;
import com.diary.utils.ThreadLocalUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;

@RestController
@RequestMapping("/upload")
public class UploadController {

    // 本地文件存储路径（用户指定的目录）
    @Value("${upload.path:C:/Users/鸡尾酒/Desktop/新建文件夹 (2)/Education/diary-backed/profile_photo/}")
    private String uploadPath;

    // 本地访问前缀（生产环境替换为域名/OSS地址）
    @Value("${upload.access-url:http://localhost:8080/profile_photo/}")
    private String accessUrl;

    // 4.1 文件上传接口
    @PostMapping
    public Result<String> upload(@RequestParam("file") MultipartFile file) throws Exception {
        // 1. 校验文件是否为空
        if (file.isEmpty()) {
            return Result.error("上传文件不能为空");
        }

        // 2. 获取当前用户ID
        Integer userId = ThreadLocalUtil.getUserId();
        if (userId == null) {
            return Result.error("用户未登录");
        }

        // 3. 确保上传目录存在
        File dir = new File(uploadPath);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        // 4. 生成文件名（按用户ID命名，覆盖旧文件）
        String originalFilename = file.getOriginalFilename();
        String suffix = originalFilename.substring(originalFilename.lastIndexOf("."));
        String newFileName = userId + suffix;

        // 5. 删除旧文件（如果存在）
        File oldFile = new File(dir, newFileName);
        if (oldFile.exists()) {
            oldFile.delete();
        }

        // 6. 保存文件到本地
        File targetFile = new File(dir, newFileName);
        try {
            file.transferTo(targetFile);
        } catch (IOException e) {
            return Result.error("文件保存失败：" + e.getMessage());
        }

        // 7. 拼接可访问的url返回
        String fileUrl = accessUrl + newFileName;
        return Result.success(fileUrl);
    }
}