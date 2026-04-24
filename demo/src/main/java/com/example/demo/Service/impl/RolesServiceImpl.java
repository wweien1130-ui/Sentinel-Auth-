package com.example.demo.Service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.demo.Entity.RolePermissions;
import com.example.demo.Entity.Roles;
import com.example.demo.Mapper.RolePermissionsMapper;
import com.example.demo.Mapper.RolesMapper;
import com.example.demo.Service.IRolePermissionsService;
import com.example.demo.Service.IRolesService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 角色表 服务实现类
 * </p>
 *
 * @author author
 * @since 2026-03-11
 */
@Service
public class RolesServiceImpl extends ServiceImpl<RolesMapper, Roles> implements IRolesService {
    @Autowired
    private RolesMapper rolesMapper;

    @Autowired
    private RolePermissionsMapper rolePermissionsMapper;

    @Override
    public PageInfo<Roles> queryPageList(Map<String, Object> params, Integer pageNum, Integer pageSize) {

        PageHelper.startPage(pageNum,pageSize);

        LambdaQueryWrapper<Roles> queryWrapper
                = new  LambdaQueryWrapper<>();

        if(params!=null){
            Object nameParam = params.get("roleName");
            if(nameParam!=null && !nameParam.toString().isEmpty()){
                queryWrapper.like(Roles::getRoleName, nameParam.toString());
            }

            Object statusParam = params.get("status");
            if(statusParam!=null && !statusParam.toString().isEmpty()){
                queryWrapper.eq(Roles::getStatus, statusParam.toString().equals("1")?1:0);
            }
        }

        List<Roles> rolesList = rolesMapper.selectList(queryWrapper);
        PageInfo<Roles> pageInfo = new PageInfo<>(rolesList);
        return pageInfo;




    }

    @Override
    public void add(Roles roles) {


        if(!roles.getRoleName().isEmpty()){
            roles.setRoleName(roles.getRoleName().trim());
        }

        if(!roles.getRoleCode().isEmpty()){
            roles.setRoleCode(roles.getRoleCode().trim());
        }

        if(!roles.getDescription().isEmpty()){
            roles.setDescription(roles.getDescription().trim());
        }
        rolesMapper.insert(roles);
    }

    @Override
    public List<Long> getPermissionIdsByRoleId(Long roleId) {
        List<RolePermissions> rolePermissions = rolePermissionsMapper.selectList(
                new LambdaQueryWrapper<RolePermissions>()
                        .eq(RolePermissions::getRoleId, roleId)
        );

        return rolePermissions.stream()
                .map(RolePermissions::getPermissionId)
                .collect(java.util.stream.Collectors.toList());
    }

    @Override
    public void deleteAllPermissionsByRoleId(Long roleId) {
        LambdaQueryWrapper<RolePermissions>queryWrapper
                = new LambdaQueryWrapper<>();
        queryWrapper.eq(RolePermissions::getRoleId,roleId);
        rolePermissionsMapper.delete(queryWrapper);
    }

    @Override
    public void assignPermissions(Long roleId, List<Long> permissionIds) {
        // 先删除该角色的所有旧权限
        deleteAllPermissionsByRoleId(roleId);

        // 再添加新权限
        if(permissionIds != null && !permissionIds.isEmpty()){
            for (Long permissionId : permissionIds) {
                RolePermissions rolePermissions = new RolePermissions();
                rolePermissions.setRoleId(roleId);
                rolePermissions.setPermissionId(permissionId);
                rolePermissions.setAssignedAt(LocalDateTime.now());
                rolePermissionsMapper.insert(rolePermissions);
            }
        }
    }


}