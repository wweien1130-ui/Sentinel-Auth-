package com.example.demo.aspect;

import cn.dev33.satoken.stp.StpUtil;
import com.example.demo.Entity.Admin;
import com.example.demo.Entity.SystemLogs;
import com.example.demo.Mapper.systemLogsMapper;
import com.example.demo.Service.AdminService;
import com.example.demo.Service.ISystemSettingsService;
import com.example.demo.annotation.SystemLog;
import com.example.demo.util.ClientInfoUtil;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.lang.reflect.Method;
import java.time.LocalDateTime;

@Aspect
@Component
@Slf4j
public class SystemLogAspect {

    @Autowired
    private systemLogsMapper systemLogsMapper;

    @Autowired
    private AdminService adminService;


    @Autowired
    private ClientInfoUtil clientInfo;
    @Autowired
    private ISystemSettingsService iSystemSettingsService;


    @Around("@annotation(com.example.demo.annotation.SystemLog)")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();
        Object result = null;
        Exception exception = null;

        // 获取方法信息用于日志
        String methodName = joinPoint.getSignature().toShortString();
        log.info("========== AOP拦截到方法: {} ==========", methodName);

        // 在方法执行前获取用户信息（特别是对于登出操作）
        Long adminIdBefore = null;
        String operatorBefore = "guest";
        try {
            boolean isLogin = StpUtil.isLogin();
            log.info("方法执行前 - 用户是否登录: {}", isLogin);
            if (isLogin) {
                Object loginId = StpUtil.getLoginId();
                log.info("方法执行前 - 登录ID: {}", loginId);
                adminIdBefore = Long.parseLong(loginId.toString());
                Admin admin = adminService.getById(adminIdBefore);
                if (admin != null) {
                    operatorBefore = admin.getName();
                    log.info("方法执行前 - 获取到用户信息: id={}, name={}", adminIdBefore, operatorBefore);
                }
            }
        } catch (Exception e) {
            log.warn("方法执行前获取用户信息失败: {}", e.getMessage());
        }

        try {
            result = joinPoint.proceed();
        } catch (Exception e) {
            exception = e;
            throw e;
        } finally {
            long endTime = System.currentTimeMillis();
            long executeTime = endTime - startTime;

            try {
                saveSystemLog(joinPoint, result, exception, executeTime, adminIdBefore, operatorBefore);
            } catch (Exception e) {
                log.error("保存系统日志失败", e);
            }
        }

        return result;
    }



    private void saveSystemLog(ProceedingJoinPoint joinPoint, Object result, Exception exception, long executeTime
            , Long adminIdBefore, String operatorBefore) {
        SystemLogs systemLog = new SystemLogs();

        // 获取请求信息
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            systemLog.setIpAddress(clientInfo.getClientIP(request));
            // 设置设备信息（从User-Agent获取）
            systemLog.setDeviceInfo(request.getHeader("User-Agent"));
        }

        // 设置操作信息
        systemLog.setActionTime(LocalDateTime.now());

        // 获取注解信息
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        SystemLog logAnnotation = method.getAnnotation(SystemLog.class);

        if (logAnnotation != null) {
            systemLog.setActionType(logAnnotation.logType().name()); // 使用枚举名称作为操作类型
            systemLog.setActionDesc(logAnnotation.value()); // 操作描述
        } else {
            // 如果没有注解，自动生成操作内容
            systemLog.setActionType("UNKNOWN");
            systemLog.setActionDesc("未知操作");
        }

        // 设置操作人：优先使用预先获取的用户信息，如果获取失败则尝试从当前会话获取
        if (adminIdBefore != null) {
            systemLog.setAdminId(adminIdBefore);
        } else {
            // 如果无法获取到用户ID，设置为默认值或根据具体情况处理
            systemLog.setAdminId(-1L); // 使用-1表示未知用户，或者可以设置为null（如果数据库允许）
        }

        // 设置操作结果
        systemLog.setResult(exception == null ? "SUCCESS" : "FAILED");
        if (exception != null) {
            systemLog.setFailureReason(exception.getMessage());
        }

        // 保存系统日志
        log.info("准备保存系统日志：操作类型={}, 操作描述={}, 操作人={}, 结果={}",
                systemLog.getActionType(),
                systemLog.getActionDesc(),
                systemLog.getAdminId(),
                systemLog.getResult());
        systemLogsMapper.insert(systemLog);

        log.debug("系统日志保存成功：{} - {} - {}",
                systemLog.getActionType(),
                systemLog.getActionDesc(),
                systemLog.getResult());
    }
}