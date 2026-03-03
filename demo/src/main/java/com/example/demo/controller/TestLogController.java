package com.example.demo.controller;

import com.example.demo.annotation.OperationLog;
import com.example.demo.response.R;
import com.example.demo.util.LogUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

/**
 * 测试操作日志功能的Controller
 */
//@Tag(name = "操作日志测试")
//@RestController
@RequestMapping("/test/log")
@Slf4j
public class TestLogController {

    @Resource
    private LogUtil logUtil;

    /**
     * 测试AOP自动记录日志（成功）
     */
    @OperationLog(module = "测试模块", operationType = "test", value = "测试AOP自动记录成功日志")
    @Operation(summary = "测试AOP自动记录成功日志")
    @GetMapping("/aop/success")
    public R<String> testAopSuccess() {
        log.info("执行测试AOP成功方法");
        return R.success("AOP自动记录成功日志测试完成");
    }

    /**
     * 测试AOP自动记录日志（失败）
     */
    @OperationLog(module = "测试模块", operationType = "test", value = "测试AOP自动记录失败日志")
    @Operation(summary = "测试AOP自动记录失败日志")
    @GetMapping("/aop/failure")
    public R<String> testAopFailure() {
        log.info("执行测试AOP失败方法");
        // 模拟业务异常
        throw new RuntimeException("测试AOP异常处理");
    }

    /**
     * 测试手动记录成功日志
     */
    @Operation(summary = "测试手动记录成功日志")
    @GetMapping("/manual/success")
    public R<String> testManualSuccess(HttpServletRequest request) {
        log.info("执行测试手动记录成功日志方法");
        
        // 手动记录成功日志
        logUtil.recordSuccessLog("测试模块", "manual", "手动记录成功日志测试", request);
        
        return R.success("手动记录成功日志测试完成");
    }

    /**
     * 测试手动记录失败日志
     */
    @Operation(summary = "测试手动记录失败日志")
    @GetMapping("/manual/failure")
    public R<String> testManualFailure(HttpServletRequest request) {
        log.info("执行测试手动记录失败日志方法");
        
        try {
            // 模拟业务逻辑
            throw new RuntimeException("测试手动记录异常");
        } catch (Exception e) {
            // 手动记录失败日志
            logUtil.recordFailureLog("测试模块", "manual", "手动记录失败日志测试", e.getMessage(), request);
            return R.fail("手动记录失败日志测试完成");
        }
    }

    /**
     * 测试用户管理相关操作日志
     */
    @OperationLog(module = "用户管理", operationType = "create", value = "新增测试用户")
    @Operation(summary = "测试用户管理操作日志")
    @PostMapping("/user/create")
    public R<String> testUserCreate(@RequestBody String userData) {
        log.info("模拟新增用户操作，用户数据：{}", userData);
        
        // 模拟业务处理
        try {
            Thread.sleep(100); // 模拟处理时间
            return R.success("用户创建成功");
        } catch (InterruptedException e) {
            throw new RuntimeException("处理中断");
        }
    }

    /**
     * 测试系统设置相关操作日志
     */
    @OperationLog(module = "系统设置", operationType = "update", value = "更新系统配置")
    @Operation(summary = "测试系统设置操作日志")
    @PutMapping("/system/update")
    public R<String> testSystemUpdate(@RequestBody String configData) {
        log.info("模拟更新系统配置，配置数据：{}", configData);
        
        // 模拟业务处理
        return R.success("系统配置更新成功");
    }

    /**
     * 测试权限管理相关操作日志
     */
    @OperationLog(module = "权限管理", operationType = "delete", value = "删除用户权限")
    @Operation(summary = "测试权限管理操作日志")
    @DeleteMapping("/permission/delete/{id}")
    public R<String> testPermissionDelete(@PathVariable Long id) {
        log.info("模拟删除用户权限，权限ID：{}", id);
        
        // 模拟业务处理
        if (id <= 0) {
            throw new RuntimeException("权限ID无效");
        }
        
        return R.success("用户权限删除成功");
    }
}