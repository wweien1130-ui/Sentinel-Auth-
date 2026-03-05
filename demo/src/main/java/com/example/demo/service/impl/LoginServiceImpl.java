package com.example.demo.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.demo.DTO.LoginDTO;
import com.example.demo.entity.Admin;
import com.example.demo.entity.SecurityLog;
import com.example.demo.exception.BussinessException;
import com.example.demo.response.R;
import com.example.demo.response.ResponseCode;
import com.example.demo.service.AdminService;
import com.example.demo.service.ISecurityLogService;
import com.example.demo.service.LoginService;
import com.example.demo.util.CaptchCache;
import com.example.demo.util.ClientInfoUtil;
//import com.example.demo.util.IpUtil;
import com.example.demo.util.PasswordUtil;
import io.swagger.v3.oas.annotations.servers.Server;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;

@Service
public class LoginServiceImpl implements LoginService {

    @Resource
    private CaptchCache captchCache;

    @Autowired
    private AdminService adminService;

    @Autowired
    private PasswordUtil passwordUtil;

    @Autowired
    private ISecurityLogService securityLogService;

    @Autowired
    private ClientInfoUtil clientInfoUtil;



    @Override
    public R<String> login(LoginDTO loginDTO) {
        if(StringUtils.isBlank(loginDTO.getCaptureId()) || StringUtils.isBlank(loginDTO.getCaptcha()) ){
            throw new BussinessException(ResponseCode.CAPTURE_ERROR);
        }


        boolean flag = captchCache.validateCaptcha(loginDTO.getCaptureId(),loginDTO.getCaptcha());
        if(!flag){
            throw new BussinessException(ResponseCode.CAPTURE_ERROR);
        }

//        LambdaQueryWrapper<Admin> queryWrapper = new LambdaQueryWrapper<>();
//        queryWrapper.eq(Admin::getUsername,loginDTO.getUsername());
//        queryWrapper.eq(Admin::getUserpwd,loginDTO.getUserpwd());
//        Admin admin = adminService.getOne(queryWrapper);


        // 使用limit 1确保只返回一条记录
        Admin admin = adminService.getOne(new LambdaQueryWrapper<Admin>()
                .eq(Admin::getUsername, loginDTO.getUsername())
                .last("LIMIT 1"));


        if(admin == null){
            throw new BussinessException(ResponseCode.USERNAME_NOT_EXIST);
        }

        // 使用密码工具类验证密码
        if (!passwordUtil.validatePassword(loginDTO.getUserpwd(), admin.getUserpwd())) {
            throw new BussinessException(ResponseCode.USERNAME_NOT_EXIST); // 为安全起见，返回相同错误
        }


        StpUtil.login(admin.getId());//自动将生成的token保存到Redis中
        
        String tokenValue = StpUtil.getTokenValue();
        
        // 记录登录安全日志
        com.example.demo.entity.ClientInfo clientInfo = clientInfoUtil.getClientInfo();
        SecurityLog securityLog = new SecurityLog();
        securityLog.setAdminId(admin.getId());
        securityLog.setActionType("login");
        securityLog.setActionDesc("用户登录系统");
        securityLog.setIpAddress(clientInfo.getIpAddress());
        securityLog.setLocation(clientInfo.getLocation());
        securityLog.setDeviceInfo(clientInfo.getUserAgent());
        securityLog.setResult("success");
        securityLog.setActionTime(LocalDateTime.now());
        securityLog.setToken(tokenValue); // 保存token用于强制下线
        
        securityLogService.save(securityLog);
        
        /**
         * 这里是直接根据用户id创建一个token，前缀为
         * **/
        return R.data(tokenValue);

    }
}