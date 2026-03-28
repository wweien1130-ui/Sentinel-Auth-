package com.example.demo.Mapper;

import com.example.demo.Entity.Roles;
import com.example.demo.Entity.UserRoles;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * <p>
 * 用户角色关联表 Mapper 接口
 * </p>
 *
 * @author author
 * @since 2026-03-19
 */
@Repository
public interface UserRolesMapper extends BaseMapper<UserRoles> {
    
    /**
     * 根据用户ID获取角色ID列表
     * @param userId 用户ID
     * @return 角色ID列表
     */
    List<Long> selectRoleIdsByUserId(@Param("userId") Long userId);
    
    /**
     * 根据角色ID删除用户角色关联
     * @param roleId 角色ID
     */
    void deleteByRoleId(@Param("roleId") Long roleId);

    List<Roles> selectRolesByUserId(Integer userId);
}