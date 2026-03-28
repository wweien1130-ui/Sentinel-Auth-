package com.example.demo.Service;

import com.example.demo.Entity.Roles;
import com.example.demo.Entity.UserRoles;
import com.baomidou.mybatisplus.extension.service.IService;
import java.util.List;

/**
 * <p>
 * 用户角色关联表 服务类
 * </p>
 *
 * @author author
 * @since 2026-03-19
 */
public interface IUserRolesService extends IService<UserRoles> {
    
    /**
     * 根据用户ID获取角色ID列表
     * @param userId 用户ID
     * @return 角色ID列表
     */
    List<Long> getRoleIdsByUserId(Long userId);
    
    /**
     * 为用户分配角色
     * @param userId 用户ID
     * @param roleIds 角色ID列表
     */
    void assignRolesToUser(Long userId, List<Long> roleIds);
    
    /**
     * 删除用户的所有角色关联
     * @param userId 用户ID
     */
    void deleteUserRoles(Long userId);
    
    /**
     * 根据角色ID删除用户角色关联
     * @param roleId 角色ID
     */
    void deleteByRoleId(Long roleId);

    List<Roles> queryUserRoles(Integer userId);

    /**
     * 获取用户角色名称列表
     * @param userId 用户ID
     * @return 角色名称列表
     */
    List<String> getUserRoles(Long userId);
}