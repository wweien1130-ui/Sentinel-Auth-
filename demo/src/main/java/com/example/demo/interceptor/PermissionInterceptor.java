package com.example.demo.interceptor;

import cn.dev33.satoken.stp.StpUtil;
import com.example.demo.Service.IPermissionAuthService;
import com.example.demo.response.R;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.PrintWriter;
import java.util.List;

/**
 * 权限验证拦截器
 * 验证用户是否有访问当前接口的权限
 */
@Component
public class PermissionInterceptor implements HandlerInterceptor {

    @Autowired
    private IPermissionAuthService permissionAuthService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 检查用户是否已登录
        if (!StpUtil.isLogin()) {
            responseError(response, "请先登录");
            return false;
        }

        // 获取当前请求的URI
        String requestUri = request.getRequestURI();

        // 检查是否需要权限验证（排除登录、公共接口等）
        if (isPublicInterface(requestUri) || !needsPermissionCheck(requestUri)) {
            return true;
        }

        // 获取当前登录用户的ID
        Long userId = Long.parseLong(StpUtil.getLoginIdAsString());

        // 获取用户的所有权限
        List<String> userPermissions = getUserPermissions(userId);

        // 检查用户是否有访问当前接口的权限
        boolean hasPermission = checkPermission(requestUri, userPermissions);

        if (!hasPermission) {
            responseError(response, "您没有访问此接口的权限");
            return false;
        }

        return true;
    }

    /**
     * 检查是否为公共接口（无需权限验证）
     */
    private boolean isPublicInterface(String uri) {
        String[] publicPaths = {
                "/login", "/logout", "/captcha", "/common", "/upload",
                "/doc.html", "/v3/api-docs", "/swagger-ui", "/webjars",
                "/department/distribution", "/log/recent",
                "/employee/",
                "/user/role/assignPermissions", "/user/role/permissions"
        };

        for (String path : publicPaths) {
            if (uri.contains(path)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 检查当前URI是否需要权限验证
     * 需要对管理端的所有接口进行权限验证
     */
    private boolean needsPermissionCheck(String uri) {
        // 拦截所有管理端接口：/admin/, /api/, /org/, /user/
        return uri.startsWith("/admin/") || 
               uri.startsWith("/api/") || 
               uri.startsWith("/org/") || 
               uri.startsWith("/user/") ||
               uri.startsWith("/system/");
    }

    /**
     * 获取用户的所有权限
     */
    private List<String> getUserPermissions(Long userId) {
        // 使用权限认证服务获取用户权限
        List<String> permissions = permissionAuthService.getUserPermissions(userId);
        
        // 调试日志
        System.out.println("========== 权限拦截器调试 ==========");
        System.out.println("用户ID: " + userId);
        System.out.println("获取到的权限数量: " + (permissions != null ? permissions.size() : 0));
        System.out.println("权限列表: " + permissions);
        System.out.println("=====================================");
        
        return permissions;
    }

    /**
     * 检查用户是否有访问指定URI的权限
     */
    private boolean checkPermission(String requestUri, List<String> userPermissions) {
        // 如果用户没有任何权限，直接拒绝
        if (userPermissions == null || userPermissions.isEmpty()) {
            System.out.println("用户没有任何权限，拒绝访问");
            return false;
        }
        
        System.out.println("检查权限: URI=" + requestUri + ", 权限列表=" + userPermissions);
        
        // 尝试匹配精确权限码
        for (String permission : userPermissions) {
            if (requestUri.contains(permission.replace(":", "/"))) {
                System.out.println("精确匹配成功: " + permission);
                return true;
            }
        }

        // 如果没有找到精确匹配，尝试其他匹配策略
        boolean hasPathPermission = hasPathBasedPermission(requestUri, userPermissions);
        System.out.println("路径匹配结果: " + hasPathPermission);
        
        return hasPathPermission;
    }

    /**
     * 基于路径的权限匹配
     */
    private boolean hasPathBasedPermission(String requestUri, List<String> userPermissions) {
        // 检查是否用户有任何权限可以访问这个路径
        // 这里可以根据具体的权限编码规则进行匹配
        for (String permissionCode : userPermissions) {
            // 示例：如果权限码是 "user:add" 或 "user:*"，则可以访问 "/users/add" 相关路径
            if (matchesPermissionPath(requestUri, permissionCode)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 检查路径是否匹配权限码
     */
    private boolean matchesPermissionPath(String requestUri, String permissionCode) {
        // 将权限码转换为路径匹配模式
        String[] parts = permissionCode.split(":");
        if (parts.length >= 2) {
            String resource = parts[0]; // 如 "user"
            String action = parts[1];   // 如 "add"

            // 检查URI是否包含资源和动作的关键字
            return requestUri.toLowerCase().contains(resource.toLowerCase()) &&
                    (action.equals("*") || requestUri.toLowerCase().contains(action.toLowerCase()));
        }
        return false;
    }

    /**
     * 返回错误响应
     */
    private void responseError(HttpServletResponse response, String message) throws Exception {
        response.setContentType("application/json;charset=UTF-8");
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);

        R<String> result = R.fail(403, message);
        ObjectMapper objectMapper = new ObjectMapper();
        String jsonResult = objectMapper.writeValueAsString(result);

        PrintWriter out = response.getWriter();
        out.print(jsonResult);
        out.flush();
        out.close();
    }
}