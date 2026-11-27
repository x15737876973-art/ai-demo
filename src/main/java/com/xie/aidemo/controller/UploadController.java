package com.xie.aidemo.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;

/**
 * 文档上传接口。
 */
@RestController
public class UploadController {

    /** 上传目录 */
    private static final String UPLOAD_DIR = "C:\\java\\ai-demo\\uploads\\";

    @PostMapping("/api/upload")
    public Object upload(@RequestParam("file") MultipartFile file) throws IOException {

        // 1. 空文件校验
        if (file.isEmpty()) {
            return "文件不能为空";
        }

        // 2. 文件名 + 扩展名校验
        String name = file.getOriginalFilename();
        if (name == null || !name.endsWith(".txt")) {
            return "只支持 .txt 文件";
        }

        // 3. 大小校验（10MB）
        if (file.getSize() > 10 * 1024 * 1024) {
            return "文件不能超过 10MB";
        }

        // 4. 确保目录存在
        File dir = new File(UPLOAD_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        // 5. 保存文件
        file.transferTo(new File(UPLOAD_DIR + name));

        // 6. 返回
        return "上传成功: " + name;
    }
}