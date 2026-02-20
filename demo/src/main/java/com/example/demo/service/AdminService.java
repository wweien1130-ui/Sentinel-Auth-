package com.example.demo.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.demo.entity.Admin;
import com.example.demo.response.R;
import org.springframework.web.multipart.MultipartFile;

public interface AdminService extends IService<Admin> {
    R<String> uploadAvatar(MultipartFile file);

    R<Long> addWithAvatar(Admin admin, MultipartFile file);
}
