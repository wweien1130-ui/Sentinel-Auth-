package com.example.demo.Service;

import com.example.demo.Entity.RolePermissions;
import com.example.demo.Entity.Roles;
import com.baomidou.mybatisplus.extension.service.IService;
import com.github.pagehelper.PageInfo;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 角色表 服务类
 * </p>
 *
 * @author author
 * @since 2026-03-11
 */
public interface IRolesService extends IService<Roles> {


    PageInfo<Roles> queryPageList(Map<String, Object> params, Integer pageNum, Integer pageSize);

    void add(Roles roles);


    List<Long> getPermissionIdsByRoleId(Long roleId);

    void deleteAllPermissionsByRoleId(Long roleId);

    void assignPermissions(Long roleId, List<Long> permissionIds);
}
