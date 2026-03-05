package com.example.demo.controller;

import cn.dev33.satoken.SaManager;
import cn.dev33.satoken.stp.StpUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

//@RestController
@Tag(name = "测试sa-token与redis连接")
@RequestMapping("/test")
public class TokenTestController {

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Operation(summary = "测试Token存储", description = "检查当前token在Redis中的存储情况")
    @GetMapping("/token")
    public String testTokenStorage() {
        // 检查当前token是否在Redis中
        String token = StpUtil.getTokenValue();
        if (token != null) {
            String tokenName = SaManager.getConfig().getTokenName();
            // 检查Sa-Token的存储键
            String tokenKey = tokenName + ":login:token:" + token;
            String sessionKey = tokenName + ":login:session:" + StpUtil.getLoginId();

            boolean tokenExists = redisTemplate.hasKey(tokenKey);
            boolean sessionExists = redisTemplate.hasKey(sessionKey);

            return String.format("token-name: %s, Token: %s, TokenKey存在: %s, SessionKey存在: %s, tokenKey=%s, sessionKey=%s",
                    tokenName, token, tokenExists, sessionExists, tokenKey, sessionKey);
        }
        return "当前未登录";
    }

    @Operation(summary = "获取SaToken相关Redis键", description = "获取所有与Sa-Token相关的Redis键")
    @GetMapping("/redis-keys")
    public List<String> getSaTokenKeys() {
        // 获取所有Sa-Token相关的键
        String tokenName = SaManager.getConfig().getTokenName();
        Set<String> keys = redisTemplate.keys(tokenName + ":*");
        return keys == null ? new ArrayList<>() : new ArrayList<>(keys);
    }
}