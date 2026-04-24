package com.example.demo.Service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.demo.DTO.LoginDTO;
import com.example.demo.Entity.Admin;
import com.example.demo.Entity.SecurityLog;
import com.example.demo.Entity.Roles;
import com.example.demo.exception.BussinessException;
import com.example.demo.response.R;
import com.example.demo.response.ResponseCode;
import com.example.demo.Service.AdminService;
import com.example.demo.Service.ISecurityLogService;
import com.example.demo.Service.IPermissionAuthService;
import com.example.demo.Service.IUsersService;
import com.example.demo.Service.LoginService;
import com.example.demo.VO.LoginResultVO;
import com.example.demo.util.CaptchCache;
import com.example.demo.util.ClientInfoUtil;
import com.example.demo.util.PasswordUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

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

    @Autowired
    private IPermissionAuthService permissionAuthService;

    @Autowired
    private IUsersService usersService;


    @Override
    public LoginResultVO login(LoginDTO loginDTO) {
        if(StringUtils.isBlank(loginDTO.getCaptureId()) || StringUtils.isBlank(loginDTO.getCaptcha()) ){
            throw new BussinessException(ResponseCode.CAPTCHA_ERROR);
        }


        boolean flag = captchCache.validateCaptcha(loginDTO.getCaptureId(),loginDTO.getCaptcha());
        if(!flag){
            throw new BussinessException(ResponseCode.CAPTCHA_ERROR);
        }


        Admin admin = adminService.getOne(new LambdaQueryWrapper<Admin>()
                .eq(Admin::getUsername, loginDTO.getUsername())
                .last("LIMIT 1"));


        if(admin == null){
            throw new BussinessException(ResponseCode.USERNAME_NOT_EXIST);
        }

        if (!passwordUtil.validatePassword(loginDTO.getUserpwd(), admin.getUserpwd())) {
            throw new BussinessException(ResponseCode.USERNAME_NOT_EXIST);
        }


        StpUtil.login(admin.getId());
        
        String tokenValue = StpUtil.getTokenValue();
        
        com.example.demo.Entity.ClientInfo clientInfo = clientInfoUtil.getClientInfo();
        SecurityLog securityLog = new SecurityLog();
        securityLog.setAdminId(admin.getId());
        securityLog.setActionType("login");
        securityLog.setActionDesc("用户登录系统");
        securityLog.setIpAddress(clientInfo.getIpAddress());

        securityLog.setDeviceInfo(clientInfo.getUserAgent());
        securityLog.setResult("success");
        securityLog.setActionTime(LocalDateTime.now());
        securityLog.setToken(tokenValue);
        
        securityLogService.save(securityLog);
        
        LoginResultVO loginResult = new LoginResultVO();
        loginResult.setToken(tokenValue);
        loginResult.setUsername(admin.getUsername());
        loginResult.setUserId(admin.getId());

        System.out.println("===== 登录调试 =====");
        System.out.println("用户ID: " + admin.getId());
        System.out.println("用户名: " + admin.getUsername());

        List<String> permissions = permissionAuthService.getUserPermissions(admin.getId());
        System.out.println("获取到的权限: " + permissions);
        loginResult.setPermissions(permissions);

        List<Roles> roles = usersService.queryUserRoles(Math.toIntExact(admin.getId()));
        System.out.println("获取到的角色: " + roles);
        List<String> roleNames = roles.stream()
                .map(Roles::getRoleName)
                .collect(Collectors.toList());
        System.out.println("角色名称: " + roleNames);
        System.out.println("===================");
        loginResult.setRoles(roleNames);

        return loginResult;

    }
}