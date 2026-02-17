package com.example.demo.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.demo.DTO.LoginDTO;
import com.example.demo.entity.Admin;
import com.example.demo.exception.BussinessException;
import com.example.demo.response.R;
import com.example.demo.response.ResponseCode;
import com.example.demo.service.AdminService;
import com.example.demo.service.LoginService;
import com.example.demo.util.CaptchCache;
import io.swagger.v3.oas.annotations.servers.Server;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

@Service
public class LoginServiceImpl implements LoginService {

    @Resource
    private CaptchCache captchCache;

    @Autowired
    private AdminService adminService;

    @Override
    public R<String> login(LoginDTO loginDTO) {
        if(StringUtils.isBlank(loginDTO.getCaptureId()) || StringUtils.isBlank(loginDTO.getCaptcha()) ){
            throw new BussinessException(ResponseCode.CAPTURE_ERROR);
        }


        boolean flag = captchCache.validateCaptcha(loginDTO.getCaptureId(),loginDTO.getCaptcha());
        if(!flag){
            throw new BussinessException(ResponseCode.CAPTURE_ERROR);
        }

        LambdaQueryWrapper<Admin> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Admin::getUsername,loginDTO.getUsername());
        queryWrapper.eq(Admin::getUserpwd,loginDTO.getUserpwd());
        Admin admin = adminService.getOne(queryWrapper);

        if(admin == null){
            throw new BussinessException(ResponseCode.USERNAME_NOT_EXIST);
        }

        StpUtil.login(admin.getId());//自动将生成的token保存到Redis中
        /**
         * 这里是直接根据用户id创建一个token，前缀为
         * **/
        return R.data(StpUtil.getTokenValue());

    }
}
