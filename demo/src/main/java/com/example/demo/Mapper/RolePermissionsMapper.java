package com.example.demo.Mapper;

import com.example.demo.Entity.RolePermissions;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * <p>
 * 角色权限关联表 Mapper 接口
 * </p>
 *
 * @author author
 * @since 2026-03-11
 */
@Repository
public interface RolePermissionsMapper extends BaseMapper<RolePermissions> {
    
    /**
     * 根据角色ID查询角色权限关联信息
     * @param roleId 角色ID
     * @return 角色权限关联信息列表
     */
    List<RolePermissions> selectByRoleId(@Param("roleId") Long roleId);
}