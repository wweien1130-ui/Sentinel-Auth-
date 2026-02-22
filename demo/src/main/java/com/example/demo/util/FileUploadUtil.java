package com.example.demo.util;

import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.UUID;


/**
 * 文件上传工具类
 */
@Component
public class FileUploadUtil {

    /**
     * 上传文件
     * @param file 文件
     * @param uploadDir 上传目录
     * @return 文件访问路径
     */
    public  String uploadFile(MultipartFile file, String uploadDir) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("上传文件不能为空");
        }

        // 检查文件类型
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new IllegalArgumentException("只允许上传图片文件");
        }

        // 创建上传目录
        File dir = new File(uploadDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        // 生成唯一文件名
        String originalFilename = file.getOriginalFilename();
        String extension = ".jpg";
        if (originalFilename != null) {
            int lastDotIndex = originalFilename.lastIndexOf('.');
            if (lastDotIndex > 0) {
                extension = originalFilename.substring(lastDotIndex);
            }
        }
        String fileName = UUID.randomUUID().toString() + extension;

        // 构建日期路径
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy/MM/dd");
        String datePath = sdf.format(new Date());
//        String filePath = uploadDir + "/" + datePath;
        String filePath = uploadDir + File.separator + datePath.replace('/', File.separatorChar);

        File dateDir = new File(filePath);
        if (!dateDir.exists()) {
            dateDir.mkdirs();
        }

        // 保存文件
//        String fullPath = filePath + "/" + fileName;
        String fullPath = filePath + File.separator + fileName;

        File dest = new File(fullPath);
        file.transferTo(dest);

        // 返回相对路径
//        return "/uploads/" + datePath + "/" + fileName;


        // 返回相对路径，使用统一的路径分隔符
        return "/uploads/" + datePath.replace('\\', '/') + "/" + fileName;

    }
}