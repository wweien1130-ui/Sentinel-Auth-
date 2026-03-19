package com.example.demo.interceptor;

import cn.dev33.satoken.stp.StpUtil;
import com.example.demo.Service.IPermissionAuthService;
import com.example.demo.annotation.RequiresPermissions;
import com.example.demo.response.R;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.PrintWriter;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;

/**
 * 基于注解的权限验证拦截器
 * 检查被@RequiresPermissions注解标记的方法的权限
 */
@Component
public class AnnotationPermissionInterceptor implements HandlerInterceptor {

    @Autowired
    private IPermissionAuthService permissionAuthService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }

        HandlerMethod handlerMethod = (HandlerMethod) handler;
        Method method = handlerMethod.getMethod();

        // 检查方法上是否有@RequiresPermissions注解
        RequiresPermissions requiresPermissions = method.getAnnotation(RequiresPermissions.class);
        if (requiresPermissions == null) {
            // 检查类上是否有@RequiresPermissions注解
            requiresPermissions = handlerMethod.getBeanType().getAnnotation(RequiresPermissions.class);
        }

        if (requiresPermissions != null) {
            // 检查用户是否已登录
            if (!StpUtil.isLogin()) {
                responseError(response, "请先登录");
                return false;
            }

            // 验证权限
            if (!checkPermission(requiresPermissions)) {
                responseError(response, "您没有访问此接口的权限");
                return false;
            }
        }

        return true;
    }

    /**
     * 检查权限
     */
    private boolean checkPermission(RequiresPermissions requiresPermissions) {
        String[] permissions = requiresPermissions.value();
        RequiresPermissions.Logical logical = requiresPermissions.logical();

        if (permissions.length == 0) {
            return true;
        }

        // 获取当前用户的所有权限
        List<String> userPermissions = getCurrentUserPermissions();

        if (logical == RequiresPermissions.Logical.AND) {
            // 必须拥有所有权限
            return Arrays.stream(permissions).allMatch(userPermissions::contains);
        } else {
            // 拥有任一权限即可
            return Arrays.stream(permissions).anyMatch(userPermissions::contains);
        }
    }

    /**
     * 获取当前用户的所有权限
     */
    private List<String> getCurrentUserPermissions() {
        // 获取当前登录用户的ID
        Long userId = Long.parseLong(StpUtil.getLoginIdAsString());
        
        // 使用权限认证服务获取用户权限
        return permissionAuthService.getUserPermissions(userId);
    }

    /**
     * 返回错误响应
     */
    private void responseError(HttpServletResponse response, String message) throws Exception {
        response.setContentType("application/json;charset=UTF-8");
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        
        R<String> result = R.fail(message);
        ObjectMapper objectMapper = new ObjectMapper();
        String jsonResult = objectMapper.writeValueAsString(result);
        
        PrintWriter out = response.getWriter();
        out.print(jsonResult);
        out.flush();
        out.close();
    }
}