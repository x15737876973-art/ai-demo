package com.xie.aidemo.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * 文档上传接口。
 */
@RestController
public class UploadController {

    private static final String UPLOAD_DIR = "C:\\java\\ai-demo\\uploads\\";

    @PostMapping("/api/upload")
    public Object upload(@RequestParam("file") MultipartFile file) {

        try {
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
                boolean ok = dir.mkdirs();
                if (!ok) {
                    return "创建目录失败: " + UPLOAD_DIR;
                }
            }

            // 5. 流式写入（不用 transferTo）
            // 不删旧文件，直接覆盖写（FileOutputStream 默认就是覆盖）
            File dest = new File(UPLOAD_DIR + name);

            try (InputStream in = file.getInputStream();
                 OutputStream out = new FileOutputStream(dest)) {
                byte[] buffer = new byte[8192];
                int len;
                while ((len = in.read(buffer)) != -1) {
                    out.write(buffer, 0, len);
                }
            }

            return "上传成功: " + name + "（重启服务后生效）";

        } catch (Exception e) {
            e.printStackTrace();
            return "上传失败: " + e.getClass().getSimpleName() + " - " + e.getMessage();
        }
    }
}