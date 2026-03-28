package com.example.demo.Service.impl;

import com.example.demo.Entity.Roles;
import com.example.demo.Entity.UserRoles;
import com.example.demo.Mapper.UserRolesMapper;
import com.example.demo.Service.IUserRolesService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * <p>
 * 用户角色关联表 服务实现类
 * </p>
 *
 * @author author
 * @since 2026-03-19
 */
@Service
public class UserRolesServiceImpl extends ServiceImpl<UserRolesMapper, UserRoles> implements IUserRolesService {

    @Autowired
    private UserRolesMapper userRolesMapper;

    @Override
    public List<Long> getRoleIdsByUserId(Long userId) {
        return userRolesMapper.selectRoleIdsByUserId(userId);
    }

    @Override
    public void assignRolesToUser(Long userId, List<Long> roleIds) {
        if (roleIds != null && !roleIds.isEmpty()) {
            // 先删除用户现有的角色关联
            deleteUserRoles(userId);

            // 为用户分配新角色
            for (Long roleId : roleIds) {
                UserRoles userRole = new UserRoles();
                userRole.setUserId(userId);
                userRole.setRoleId(roleId);
                userRole.setAssignedAt(LocalDateTime.now());
                save(userRole);
            }
        }
    }

    @Override
    public void deleteUserRoles(Long userId) {
        LambdaQueryWrapper<UserRoles> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UserRoles::getUserId, userId);
        remove(queryWrapper);
    }

    @Override
    public void deleteByRoleId(Long roleId) {
        userRolesMapper.deleteByRoleId(roleId);
    }

    @Override
    public List<Roles> queryUserRoles(Integer userId) {
        return userRolesMapper.selectRolesByUserId(userId);
    }

    @Override
    public List<String> getUserRoles(Long userId) {
        List<Roles> roles = userRolesMapper.selectRolesByUserId(userId.intValue());
        return roles.stream().map(Roles::getRoleName).toList();
    }
}