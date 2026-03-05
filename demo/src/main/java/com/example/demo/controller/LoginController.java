package com.example.demo.controller;


import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.demo.DTO.LoginDTO;
import com.example.demo.annotation.OperationLog;
import com.example.demo.exception.BussinessException;
import com.example.demo.response.R;
import com.example.demo.response.ResponseCode;
import com.example.demo.service.LoginService;
import com.example.demo.util.CaptchCache;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@Tag(name = "登录模块", description = "登录模块相关接口")
@RestController
//@RequestMapping(value = "/login", method = RequestMethod.POST)
public class LoginController {
    /**
     * 1.验证码验证
     * 2.用户名密码验证
     * 3.登录成功，返回token
     **/



    @Autowired
    private LoginService loginService;

    @OperationLog(module = "登录模块",operationType = "LOGIN",value = "用户登录")
    @Operation(summary = "用户登录", description = "用户登录并返回token")
    @PostMapping("/login")  // 使用PostMapping处理POST请求
    @CrossOrigin
    public R<String> Login(@RequestBody LoginDTO loginDTO){

        return loginService.login(loginDTO);
    }


    @OperationLog(module = "登录模块",operationType = "LOGOUT",value = "用户登出")
    @Operation(summary = "用户登出", description = "用户登出并清理token")
    @PostMapping("/logout")
    public  R<String> logout(){
//        StpUtil.logout(StpUtil.getLoginIdAsString());
        String tokenValue = StpUtil.getTokenValue();
        StpUtil.logoutByTokenValue(tokenValue);
        return R.success("登出成功");
    }
}