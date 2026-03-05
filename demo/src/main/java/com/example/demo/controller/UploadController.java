package com.example.demo.controller;

import com.example.demo.response.R;
import com.example.demo.util.AliyunOSSOperator;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.xml.transform.Result;
import java.util.Objects;

@RestController
@Tag(name = "阿里云OSS文件上传")
@Slf4j
public class UploadController {
    //    本地磁盘文件上传
    /*
    @PostMapping("/upload")
    public Result upload(String name, Integer age, MultipartFile file){
        log.info("文件上传：{},{},{}",name,age,file);
        //获取原始文件名
        String originalFilename = file.getOriginalFilename();

        //新的文件名
        String substring = null;
        if (originalFilename != null) {
            substring = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        String s = UUID.randomUUID().toString() + substring;


        //保存到服务器的路径
        try {
            file.transferTo(new File("D:\\CODE_3\\idea\\maven1\\web-ai-project02\\tlias-web-managemenr\\src\\main\\resources\\test\\"
                    +s));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }


        return Result.success();


    }*/

    @Autowired
    private AliyunOSSOperator aliyunOSSOperator;
    //    阿里云OSS文件上传
    @Operation(summary = "文件上传", description = "上传文件到阿里云OSS")
    @PostMapping("/upload")
    public R<String> upload(MultipartFile file) throws Exception {
        log.info("文件上传:{}",file.getOriginalFilename());
        //将文件交给oss存储管理
        String url = aliyunOSSOperator.upload(file.getBytes(), Objects.requireNonNull(file.getOriginalFilename()));
        log.info("文件上传成功,访问路径:{}",url);
        // 将URL包装在Map对象中
//        Map<String, String> resultMap = new HashMap<>();
//        resultMap.put("url", url);
        return R.data(url);
    }
}