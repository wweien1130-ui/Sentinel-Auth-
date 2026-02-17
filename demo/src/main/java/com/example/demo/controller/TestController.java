package com.example.demo.controller;

import cn.dev33.satoken.stp.StpUtil;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/debug")
public class TestController {
    @GetMapping("/test-login")
    public String testLogin() {
        try {
            // 测试Sa-Token是否正常工作
            StpUtil.login(9999L);
            String token = StpUtil.getTokenValue();
            boolean isLogin = StpUtil.isLogin();

            return String.format("登录测试 - Token: %s, 是否登录: %s", token, isLogin);
        } catch (Exception e) {
            return "Sa-Token测试失败: " + e.getClass().getName() + ": " + e.getMessage();
        }
    }

}
