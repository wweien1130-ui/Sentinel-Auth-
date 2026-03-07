package com.example.demo.Service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.demo.Entity.Admin;
import com.example.demo.response.R;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface AdminService extends IService<Admin> {
    /**
     * 修改用户信息
     * **/
    R<String> uploadAvatar(MultipartFile file);

    /**
     * 选择性添加
     * **/
    R<Long> addWithAvatar(Admin admin, MultipartFile file);

    /**
     * 批量删除
     * **/
    R<Void> batchDelete(List<Long> ids);

    /**
     * 修改管理员信息并上传头像
     * **/
    R<Long> updateWithAvatar(Admin admin, MultipartFile file);
}
