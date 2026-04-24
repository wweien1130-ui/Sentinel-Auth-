package com.example.demo.Controller;


import cn.dev33.satoken.stp.StpUtil;
import com.example.demo.DTO.LoginDTO;
import com.example.demo.VO.LoginResultVO;
import com.example.demo.annotation.OperationLog;
import com.example.demo.annotation.SystemLog;
import com.example.demo.annotation.SystemLogType;
import com.example.demo.response.R;
import com.example.demo.Service.LoginService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Tag(name = "登录模块", description = "登录模块相关接口")
@RestController
public class LoginController {

    @Autowired
    private LoginService loginService;

    @SystemLog(value = "用户登录", logType = SystemLogType.LOGIN)
    @Operation(summary = "用户登录", description = "用户登录并返回token和权限信息")
    @PostMapping("/login")
    @CrossOrigin
    public R<LoginResultVO> Login(@RequestBody LoginDTO loginDTO){

        LoginResultVO loginResult = loginService.login(loginDTO);
        return R.data(loginResult);
    }


    @SystemLog(value = "用户登出", logType = SystemLogType.LOGIN)
    @Operation(summary = "用户登出", description = "用户登出并清理token")
    @PostMapping("/logout")
    public  R<String> logout(){
        String tokenValue = StpUtil.getTokenValue();
        StpUtil.logoutByTokenValue(tokenValue);
        return R.success("登出成功");
    }
}