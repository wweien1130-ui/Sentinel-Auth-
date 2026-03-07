package com.example.demo.util;

import com.example.demo.Entity.OperationLog;
import com.example.demo.Service.OperationLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;

/**
 * 操作日志工具类
 * 提供手动记录操作日志的方法
 */
@Component
@Slf4j
public class LogUtil {

    @Autowired
    private OperationLogService operationLogService;

    /**
     * 记录操作日志
     */
    public void recordLog(String module, String operationType, String operationContent, String status, String errorMessage) {
        recordLog(module, operationType, operationContent, status, errorMessage, null);
    }

    /**
     * 记录操作日志（带请求信息）
     */
    public void recordLog(String module, String operationType, String operationContent, 
                         String status, String errorMessage, HttpServletRequest request) {
        OperationLog operationLog = new OperationLog();
        
        // 设置操作信息
        operationLog.setModule(module);
        operationLog.setOperationType(operationType);
        operationLog.setOperationContent(operationContent);
        operationLog.setStatus(status);
        operationLog.setErrorMessage(errorMessage);
        operationLog.setOperationTime(LocalDateTime.now());
        
        // 设置操作人（TODO: 从安全上下文获取）
        operationLog.setAdminId(1L);
        operationLog.setOperator("admin");
        
        // 设置请求信息
        if (request != null) {
            operationLog.setIpAddress(getClientIP(request));
            operationLog.setRequestMethod(request.getMethod());
            operationLog.setRequestUrl(request.getRequestURI());
            operationLog.setUserAgent(request.getHeader("User-Agent"));
        }
        
        try {
            operationLogService.save(operationLog);
            log.debug("操作日志记录成功：{} - {} - {}", module, operationType, status);
        } catch (Exception e) {
            log.error("记录操作日志失败", e);
        }
    }

    /**
     * 记录成功操作日志
     */
    public void recordSuccessLog(String module, String operationType, String operationContent) {
        recordLog(module, operationType, operationContent, "success", null);
    }

    /**
     * 记录成功操作日志（带请求信息）
     */
    public void recordSuccessLog(String module, String operationType, String operationContent, HttpServletRequest request) {
        recordLog(module, operationType, operationContent, "success", null, request);
    }

    /**
     * 记录失败操作日志
     */
    public void recordFailureLog(String module, String operationType, String operationContent, String errorMessage) {
        recordLog(module, operationType, operationContent, "failure", errorMessage);
    }

    /**
     * 记录失败操作日志（带请求信息）
     */
    public void recordFailureLog(String module, String operationType, String operationContent, String errorMessage, HttpServletRequest request) {
        recordLog(module, operationType, operationContent, "failure", errorMessage, request);
    }

    /**
     * 获取客户端真实IP地址
     */
    private String getClientIP(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        
        if (ip != null && ip.length() > 15 && ip.indexOf(",") > 0) {
            ip = ip.substring(0, ip.indexOf(","));
        }
        
        return ip;
    }
}