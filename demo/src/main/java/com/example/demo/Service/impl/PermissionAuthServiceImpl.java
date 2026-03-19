package com.example.demo.Service.impl;

import com.example.demo.Entity.Permissions;
import com.example.demo.Entity.RolePermissions;
import com.example.demo.Mapper.PermissionsMapper;
import com.example.demo.Mapper.RolePermissionsMapper;
import com.example.demo.Service.IPermissionAuthService;
import com.example.demo.Service.IUserRolesService;
import com.example.demo.Service.IUsersService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 权限认证服务实现
 */
@Service
public class PermissionAuthServiceImpl implements IPermissionAuthService {

    @Autowired
    private RolePermissionsMapper rolePermissionsMapper;
    
    @Autowired
    private PermissionsMapper permissionsMapper;
    
    @Autowired
    private IUserRolesService userRolesService;
    
    @Autowired
    private IUsersService usersService;

    @Override
    public List<String> getUserPermissions(Long userId) {
        // 获取用户的角色ID列表
        List<Long> roleIds = getUserRoleIds(userId);
        
        // 获取角色对应的权限ID列表
        List<Long> permissionIds = roleIds.stream()
                .flatMap(roleId -> getPermissionIdsByRoleId(roleId).stream())
                .distinct()
                .collect(Collectors.toList());
        
        // 获取权限码列表
        return permissionIds.stream()
                .map(permissionId -> {
                    Permissions permission = permissionsMapper.selectById(permissionId);
                    return permission != null ? permission.getCode() : null;
                })
                .filter(code -> code != null)
                .collect(Collectors.toList());
    }

    @Override
    public List<Long> getUserRoleIds(Long userId) {
        // 通过用户ID获取角色ID列表
        return usersService.getRoleIdsByUserId(userId);
    }

    @Override
    public boolean hasPermission(Long userId, String permissionCode) {
        List<String> userPermissions = getUserPermissions(userId);
        return userPermissions.contains(permissionCode);
    }

    @Override
    public boolean hasRole(Long userId, Long roleId) {
        List<Long> userRoleIds = getUserRoleIds(userId);
        return userRoleIds.contains(roleId);
    }
    
    /**
     * 根据角色ID获取权限ID列表
     */
    private List<Long> getPermissionIdsByRoleId(Long roleId) {
        List<RolePermissions> rolePermissions = rolePermissionsMapper.selectByRoleId(roleId);
        return rolePermissions.stream()
                .map(RolePermissions::getPermissionId)
                .collect(Collectors.toList());
    }
}