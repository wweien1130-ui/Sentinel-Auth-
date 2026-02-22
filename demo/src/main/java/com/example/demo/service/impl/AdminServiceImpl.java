package com.example.demo.service.impl;

import lombok.extern.slf4j.Slf4j;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.demo.entity.Admin;
import com.example.demo.exception.BussinessException;
import com.example.demo.mapper.AdminMapper;
import com.example.demo.response.R;
import com.example.demo.response.ResponseCode;
import com.example.demo.service.AdminService;
import com.example.demo.util.AliyunOSSOperator;
import com.example.demo.util.FileUploadUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.IOException;
import java.util.Objects;

@Service
@Slf4j
public class AdminServiceImpl extends ServiceImpl<AdminMapper, Admin> implements AdminService {

    @Resource
    private FileUploadUtil fileUploadUtil;

    @Resource
    private AliyunOSSOperator aliyunOSSOperator;

    @Override
    public R<String> uploadAvatar(MultipartFile file) {
        log.info("开始上传头像，文件名: {}", file != null ? file.getOriginalFilename() : "null");

        if (file == null || file.isEmpty()) {
            log.warn("上传文件为空");
            return R.fail(ResponseCode.FILE_UPLOAD_NULL.getCode(), ResponseCode.FILE_UPLOAD_NULL.getMessage());
        }

        try {
            String filePath = fileUploadUtil.uploadFile(file, "./temp_uploads");
            log.info("头像上传成功，路径: {}", filePath);
            return R.data(filePath);
        } catch (Exception e) {
            log.error("头像上传失败", e);
            return R.fail(ResponseCode.FILE_UPLOAD_ERROR.getCode(), "文件上传失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public R<Long> addWithAvatar(Admin admin, MultipartFile file) {
        log.info("开始添加管理员并上传头像，用户名: {}", admin.getUsername());

        try {
            // 先检查用户名是否存在
            LambdaQueryWrapper<Admin> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(Admin::getUsername, admin.getUsername());
            long count = count(queryWrapper);
            if(count > 0){
                log.warn("用户名已存在: {}", admin.getUsername());
                throw new BussinessException(ResponseCode.USERNAME_EXIST);
            }

            String avatarPath = null;
            if (file != null && !file.isEmpty()) {
                log.info("开始上传头像文件: {}", file.getOriginalFilename());
                // 上传头像(到阿里云OSS)
                try {
                    avatarPath = aliyunOSSOperator.upload(file.getBytes(), Objects.requireNonNull(file.getOriginalFilename()));
                    log.info("头像上传到OSS成功，路径: {}", avatarPath);
                } catch (Exception e) {
                    log.error("头像上传到OSS失败", e);
                    throw new RuntimeException("头像上传失败: " + e.getMessage(), e);
                }

                // 将头像路径设置到admin对象中
                admin.setHeadurl(avatarPath);
            } else {
                log.info("没有提供头像文件，将创建无头像用户");
            }

            // 保存管理员信息
            boolean result = save(admin);

            // 说明：
            // - 只要 save 返回 true，就认为创建成功
            // - admin.getId() 在使用自增主键 (IdType.AUTO) 时，正常情况下会被回填
            if(result) {
                log.info("管理员创建成功，ID: {}", admin.getId());
                return R.data(admin.getId());
            } else {
                log.error("管理员创建失败");
                return R.fail(ResponseCode.ERROR.getCode(), "管理员创建失败");
            }

        } catch (BussinessException e) {
            log.warn("业务异常: {}", e.getMessage());
            return R.fail(e.getCode(), e.getMessage());
        } catch (Exception e) {
            log.error("添加管理员并上传头像时发生异常", e);
            return R.fail(ResponseCode.FILE_UPLOAD_ERROR.getCode(), "操作失败: " + e.getMessage());
        }
    }
}