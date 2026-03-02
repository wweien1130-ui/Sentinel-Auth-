package com.example.demo.aspect;

import com.example.demo.annotation.OperationLog;
//import com.example.demo.entity.OperationLog;
import com.example.demo.service.OperationLogService;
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

/**
 * 操作日志切面
 * 自动记录被@OperationLog注解标记的方法操作日志
 */
@Aspect
@Component
@Slf4j
public class OperationLogAspect {

    @Autowired
    private OperationLogService operationLogService;

    @Around("@annotation(com.example.demo.annotation.OperationLog)")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();
        Object result = null;
        Exception exception = null;

        try {
            result = joinPoint.proceed();
        } catch (Exception e) {
            exception = e;
            throw e;
        } finally {
            long endTime = System.currentTimeMillis();
            long executeTime = endTime - startTime;

            try {
                saveOperationLog(joinPoint, result, exception, executeTime);
            } catch (Exception e) {
                log.error("保存操作日志失败", e);
            }
        }

        return result;
    }

    private void saveOperationLog(ProceedingJoinPoint joinPoint, Object result, Exception exception, long executeTime) {
        com.example.demo.entity.OperationLog operationLog = new com.example.demo.entity.OperationLog();

        // 获取请求信息
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            operationLog.setIpAddress(getClientIP(request));
            operationLog.setRequestMethod(request.getMethod());
            operationLog.setRequestUrl(request.getRequestURI());
            operationLog.setUserAgent(request.getHeader("User-Agent"));
        }

        // 设置操作信息
        operationLog.setOperationTime(LocalDateTime.now());
        operationLog.setExecuteTime(executeTime);
        operationLog.setStatus(exception == null ? "success" : "failure");

        if (exception != null) {
            operationLog.setErrorMessage(exception.getMessage());
        }

        // 获取注解信息
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        OperationLog logAnnotation = method.getAnnotation(OperationLog.class);

        if (logAnnotation != null) {
            operationLog.setModule(logAnnotation.module());
            operationLog.setOperationType(logAnnotation.operationType());
            // 优先使用注解中的操作内容，如果为空则自动生成
            String operationContent = logAnnotation.value();
            if (operationContent == null || operationContent.trim().isEmpty()) {
                operationContent = generateOperationContent(method, joinPoint.getArgs(), result, exception);
            }
            operationLog.setOperationContent(operationContent);
        } else {
            // 如果没有注解，自动生成操作内容和模块信息
            operationLog.setModule(method.getDeclaringClass().getSimpleName());
            operationLog.setOperationType("execute");
            operationLog.setOperationContent(generateOperationContent(method, joinPoint.getArgs(), result, exception));
        }

        // 设置操作人（从当前登录用户获取）
        // TODO: 从安全上下文获取当前登录用户信息
        operationLog.setAdminId(1L); // 临时写死，实际应从安全上下文获取
        operationLog.setOperator("admin"); // 临时写死，实际应从安全上下文获取

        // 保存操作日志
        operationLogService.save(operationLog);

        log.debug("操作日志保存成功：{} - {} - {}",
                operationLog.getModule(),
                operationLog.getOperationType(),
                operationLog.getStatus());
    }

    /**
     * 获取客户端真实IP地址
     */
    private String getClientIP(HttpServletRequest request) {
        String[] headers = {
                "X-Forwarded-For",
                "X-Real-IP",
                "Proxy-Client-IP",
                "WL-Proxy-Client-IP",
                "HTTP_CLIENT_IP",
                "HTTP_X_FORWARDED_FOR"
        };

        for (String header : headers) {
            String ip = request.getHeader(header);
            if (isValidIP(ip)) {
                // 对于通过多个代理的情况，第一个IP为客户端真实IP
                if (ip.contains(",")) {
                    ip = ip.split(",")[0].trim();
                }
                return ip;
            }
        }

        return request.getRemoteAddr();
    }

    /**
     * 验证IP地址是否有效
     */
    private boolean isValidIP(String ip) {
        return ip != null && ip.length() > 0 && !"unknown".equalsIgnoreCase(ip)
                && !"0:0:0:0:0:0:0:1".equals(ip);
    }

    /**
     * 自动生成操作内容
     */
    private String generateOperationContent(Method method, Object[] args, Object result, Exception exception) {
        StringBuilder content = new StringBuilder();

        // 获取方法名和类名
        String className = method.getDeclaringClass().getSimpleName();
        String methodName = method.getName();

        // 根据方法名推断操作类型
        if (methodName.startsWith("add") || methodName.startsWith("create") || methodName.startsWith("save")) {
            content.append("新增");
        } else if (methodName.startsWith("update") || methodName.startsWith("modify")) {
            content.append("修改");
        } else if (methodName.startsWith("delete") || methodName.startsWith("remove")) {
            content.append("删除");
        } else if (methodName.startsWith("get") || methodName.startsWith("query") || methodName.startsWith("list")) {
            content.append("查询");
        } else if (methodName.startsWith("login")) {
            content.append("登录");
        } else if (methodName.startsWith("logout")) {
            content.append("登出");
        } else {
            content.append("执行");
        }

        // 添加类名信息
        if (className.endsWith("Controller")) {
            content.append(className.replace("Controller", ""));
        } else {
            content.append(className);
        }

        // 添加操作结果
        if (exception != null) {
            content.append("失败");
        } else {
            content.append("成功");
        }

        return content.toString();
    }
}