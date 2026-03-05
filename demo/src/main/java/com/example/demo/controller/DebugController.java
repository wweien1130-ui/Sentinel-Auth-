package com.example.demo.controller;

import cn.dev33.satoken.SaManager;
import cn.dev33.satoken.dao.SaTokenDao;
import cn.dev33.satoken.stp.StpUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;

//@RestController
@Tag(name = "调试信息接口")
@RequestMapping("/debug")
public class DebugController {

    @Autowired(required = false)
    private SaTokenDao saTokenDao;

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Operation(summary = "获取Sa-Token信息", description = "获取Sa-Token配置和Redis连接相关信息")
    @GetMapping("/sa-token-info")
    public String getSaTokenInfo() {
        StringBuilder info = new StringBuilder();

        // 1. 检查SaTokenDao实例
        info.append("SaTokenDao实例: ").append(saTokenDao).append("\n");
        if (saTokenDao != null) {
            info.append("SaTokenDao类名: ").append(saTokenDao.getClass().getName()).append("\n");
        }

        // 2. 检查当前token
        String token = StpUtil.getTokenValue();
        info.append("当前Token: ").append(token).append("\n");

        // 3. 检查Redis中Sa-Token相关键
        String tokenName = SaManager.getConfig().getTokenName();
        var saKeys = redisTemplate.keys(tokenName + ":*");
        info.append("Sa-Token token-name: ").append(tokenName).append("\n");
        info.append("Redis中Sa-Token键数量: ").append(saKeys != null ? saKeys.size() : 0).append("\n");
        if (saKeys != null && !saKeys.isEmpty()) {
            info.append("Sa-Token键列表示例(可能较多): ").append(saKeys).append("\n");
        }

        // 4. 检查Redis连接
        try {
            redisTemplate.opsForValue().set("debug-test", "test-value", Duration.ofSeconds(10));
            String testValue = redisTemplate.opsForValue().get("debug-test");
            info.append("Redis连接测试: 成功 (").append(testValue).append(")\n");
        } catch (Exception e) {
            info.append("Redis连接测试: 失败 - ").append(e.getMessage()).append("\n");
        }

        return info.toString();
    }
}