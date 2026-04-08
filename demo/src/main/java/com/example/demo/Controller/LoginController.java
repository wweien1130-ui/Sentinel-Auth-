package com.example.demo.Controller;


import cn.dev33.satoken.stp.StpUtil;
import com.example.demo.DTO.LoginDTO;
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
//@RequestMapping(value = "/login", method = RequestMethod.POST)
public class LoginController {
    /**
     * 1.验证码验证
     * 2.用户名密码验证
     * 3.登录成功，返回token
     **/



    @Autowired
    private LoginService loginService;

    @SystemLog(value = "用户登录", logType = SystemLogType.LOGIN)
    @Operation(summary = "用户登录", description = "用户登录并返回token")
    @PostMapping("/login")  // 使用PostMapping处理POST请求
    @CrossOrigin
    public R<String> Login(@RequestBody LoginDTO loginDTO){

        String  login = loginService.login(loginDTO);
        return R.data(login);
    }


    @SystemLog(value = "用户登出", logType = SystemLogType.LOGIN)
    @Operation(summary = "用户登出", description = "用户登出并清理token")
    @PostMapping("/logout")
    public  R<String> logout(){
//        StpUtil.logout(StpUtil.getLoginIdAsString());
        String tokenValue = StpUtil.getTokenValue();
        StpUtil.logoutByTokenValue(tokenValue);
        return R.success("登出成功");
    }
}