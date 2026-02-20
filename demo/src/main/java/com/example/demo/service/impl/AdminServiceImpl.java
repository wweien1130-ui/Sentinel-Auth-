package com.example.demo.service.impl;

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
public class AdminServiceImpl extends ServiceImpl<AdminMapper, Admin> implements AdminService {

    @Resource
    private FileUploadUtil fileUploadUtil;

    @Resource
    private AliyunOSSOperator aliyunOSSOperator;

    @Override
    public R<String> uploadAvatar(MultipartFile file) {
        if (file.isEmpty()) {
//            return R.error("上传文件不能为空");
            return R.fail(ResponseCode.FILE_UPLOAD_NULL);
        }

        try {
            String filePath = fileUploadUtil.uploadFile(file, "./temp_uploads");
            return R.data(filePath);
        } catch (IOException e) {
//            e.printStackTrace();
//            return R.error("文件上传失败: " + e.getMessage);
            return R.fail(ResponseCode.FILE_UPLOAD_ERROR);
        }
    }

    @Override
    @Transactional
    public R<Long> addWithAvatar(Admin admin, MultipartFile file) {
        try {
            // 先检查用户名是否存在
            LambdaQueryWrapper<Admin> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(Admin::getUsername, admin.getUsername());
            long count = count(queryWrapper);
            if(count > 0){
                throw new BussinessException(ResponseCode.USERNAME_EXIST);
            }

            String avatarPath = null;
            if (file != null && !file.isEmpty()) {
                // 上传头像(到本地磁盘)
//                avatarPath = fileUploadUtil.uploadFile(file, "./uploads");
                // 上传头像(到阿里云OSS)
                avatarPath = aliyunOSSOperator.upload(file.getBytes(), Objects.requireNonNull(file.getOriginalFilename()));

                // 将头像路径设置到admin对象中
                admin.setHeadurl(avatarPath);
            }

            // 保存管理员信息
//            save(admin);

            boolean result = save(admin);

            if(result && admin.getId() != null) {
                return R.data(admin.getId());
            } else {
                return R.fail(ResponseCode.ERROR);
            }

//            return R.data(admin.getId());

        } catch (Exception e) {
//            e.printStackTrace();
            return R.fail(ResponseCode.FILE_UPLOAD_ERROR);
        }
    }
}
