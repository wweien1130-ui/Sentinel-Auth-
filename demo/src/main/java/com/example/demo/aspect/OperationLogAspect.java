package com.example.demo.aspect;

import cn.dev33.satoken.stp.StpUtil;
import com.example.demo.annotation.OperationLog;
//import com.example.demo.entity.OperationLog;
import com.example.demo.Entity.Admin;
import com.example.demo.Service.AdminService;
import com.example.demo.Service.OperationLogService;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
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
@ConditionalOnProperty(name = "app.operation-log.enabled", havingValue = "true", matchIfMissing = true)
@Component
@Slf4j
public class OperationLogAspect {

    @Autowired
    private OperationLogService operationLogService;

    @Autowired
    private AdminService adminService;

    @Around("@annotation(com.example.demo.annotation.OperationLog)")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();
        Object result = null;
        Exception exception = null;

        /**/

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
                saveOperationLog(joinPoint, result, exception, executeTime, adminIdBefore, operatorBefore);
            } catch (Exception e) {
                log.error("保存操作日志失败", e);
            }
        }

        return result;
    }

    private void saveOperationLog(ProceedingJoinPoint joinPoint, Object result, Exception exception, long executeTime
    , Long adminIdBefore, String operatorBefore) {
        com.example.demo.Entity.OperationLog operationLog = new com.example.demo.Entity.OperationLog();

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
//        operationLog.setAdminId(1L); // 临时写死，实际应从安全上下文获取
//        operationLog.setOperator("admin"); // 临时写死，实际应从安全上下文获取
        //设置操作人（从sa-token中获取当前登录用户信息）
        // setCurrentOperatorInLog(operationLog);

        // 设置操作人：优先使用预先获取的用户信息，如果获取失败则尝试从当前会话获取
        // 对于登出操作，必须使用预先获取的用户信息，因为登出后无法获取
        if (adminIdBefore != null) {
            operationLog.setAdminId(adminIdBefore);
            operationLog.setOperator(operatorBefore);
            log.info("登出操作日志-使用预先获取的用户信息：adminId={}, operator={}", adminIdBefore, operatorBefore);
        } else {
            // 备用方案：尝试从当前会话获取
            log.warn("预先获取的用户信息为空，尝试从当前会话获取");
            setCurrentOperatorInLog(operationLog);
        }

        // 保存操作日志
        log.info("准备保存操作日志：模块={}, 操作类型={}, 操作内容={}, 操作人={}, 状态={}",
                operationLog.getModule(),
                operationLog.getOperationType(),
                operationLog.getOperationContent(),
                operationLog.getOperator(),
                operationLog.getStatus());
        operationLogService.save(operationLog);

        log.debug("操作日志保存成功：{} - {} - {}",
                operationLog.getModule(),
                operationLog.getOperationType(),
                operationLog.getStatus());
    }


    //设置操作人（从sa-token中获取当前登录用户信息）
    private void setCurrentOperatorInLog(com.example.demo.Entity.OperationLog operationLog) {
        try {
            //检查当前用户是否登录
            if(StpUtil.isLogin()){
                //通过
                Object loginId = StpUtil.getLoginId();
                Long adminId =  Long.parseLong(loginId.toString());
                Admin admin = adminService.getById(adminId);
                if(admin != null){
                    operationLog.setAdminId(admin.getId());
                    operationLog.setOperator(admin.getName());
                }

            }else{
                operationLog.setAdminId(null); // 未登录用户默认名称
                operationLog.setOperator("guest");
            }

        } catch (NumberFormatException e) {
            log.error("获取当前登录用户信息失败", e);
            // 出错时使用默认值
            operationLog.setAdminId(null);
            operationLog.setOperator("系统错误");
        }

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





    /**
     * 获取当前请求的IP地址、设备信息和地理位置
     */
    public ClientInfo getClientInfo() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            String ipAddress = getClientIP(request);
            String userAgent = request.getHeader("User-Agent");
            // 地理位置可以通过IP查询API获取，这里暂时设为unknown
            String location = "unknown";
            return new ClientInfo(ipAddress, userAgent, location);
        }
        return new ClientInfo("unknown", "unknown", "unknown");
    }

    /**
     * 客户端信息内部类
     */
    public static class ClientInfo {
        private String ipAddress;
        private String userAgent;
        private String location;

        public ClientInfo(String ipAddress, String userAgent, String location) {
            this.ipAddress = ipAddress;
            this.userAgent = userAgent;
            this.location = location;
        }

        public String getIpAddress() { return ipAddress; }
        public String getUserAgent() { return userAgent; }
        public String getLocation() { return location; }

        public void setIpAddress(String ipAddress) { this.ipAddress = ipAddress; }
        public void setUserAgent(String userAgent) { this.userAgent = userAgent; }
        public void setLocation(String location) { this.location = location; }
    }








}