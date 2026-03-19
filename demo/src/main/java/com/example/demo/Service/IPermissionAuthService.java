package com.example.demo.Service;

import java.util.List;

/**
 * 权限认证服务接口
 * 提供用户权限相关的操作
 */
public interface IPermissionAuthService {
    
    /**
     * 获取用户的所有权限码
     * @param userId 用户ID
     * @return 权限码列表
     */
    List<String> getUserPermissions(Long userId);
    
    /**
     * 获取用户的所有角色ID
     * @param userId 用户ID
     * @return 角色ID列表
     */
    List<Long> getUserRoleIds(Long userId);
    
    /**
     * 检查用户是否有指定权限
     * @param userId 用户ID
     * @param permissionCode 权限码
     * @return 是否有权限
     */
    boolean hasPermission(Long userId, String permissionCode);
    
    /**
     * 检查用户是否有指定角色
     * @param userId 用户ID
     * @param roleId 角色ID
     * @return 是否有角色
     */
    boolean hasRole(Long userId, Long roleId);
}