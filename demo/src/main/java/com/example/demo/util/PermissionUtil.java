package com.example.demo.util;

import cn.dev33.satoken.stp.StpUtil;
import com.example.demo.Service.IPermissionAuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 权限工具类
 * 提供便捷的权限检查方法
 */
@Component
public class PermissionUtil {

    @Autowired
    private IPermissionAuthService permissionAuthService;

    /**
     * 检查当前登录用户是否有指定权限
     * @param permissionCode 权限码
     * @return 是否有权限
     */
    public boolean hasPermission(String permissionCode) {
        if (!StpUtil.isLogin()) {
            return false;
        }
        Long userId = Long.parseLong(StpUtil.getLoginIdAsString());
        return permissionAuthService.hasPermission(userId, permissionCode);
    }

    /**
     * 检查当前登录用户是否有指定角色
     * @param roleId 角色ID
     * @return 是否有角色
     */
    public boolean hasRole(Long roleId) {
        if (!StpUtil.isLogin()) {
            return false;
        }
        Long userId = Long.parseLong(StpUtil.getLoginIdAsString());
        return permissionAuthService.hasRole(userId, roleId);
    }

    /**
     * 检查指定用户是否有指定权限
     * @param userId 用户ID
     * @param permissionCode 权限码
     * @return 是否有权限
     */
    public boolean hasPermission(Long userId, String permissionCode) {
        return permissionAuthService.hasPermission(userId, permissionCode);
    }

    /**
     * 检查指定用户是否有指定角色
     * @param userId 用户ID
     * @param roleId 角色ID
     * @return 是否有角色
     */
    public boolean hasRole(Long userId, Long roleId) {
        return permissionAuthService.hasRole(userId, roleId);
    }
}