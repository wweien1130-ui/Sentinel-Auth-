package com.example.demo.Service;

import com.example.demo.DTO.UserDTO.UserAddDTO;
import com.example.demo.DTO.UserDTO.UserListDTO;
import com.example.demo.Entity.Roles;
import com.example.demo.Entity.Users;
import com.baomidou.mybatisplus.extension.service.IService;
import com.github.pagehelper.PageInfo;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 用户表 服务类
 * </p>
 *
 * @author author
 * @since 2026-03-10
 */
public interface IUsersService extends IService<Users> {

    PageInfo<UserListDTO> queryPageList(Map<String, Object> params, Integer pageNum, Integer pageSize);

    void addWithAvatar(UserAddDTO userAddDTO);

    String uploadAvatar(MultipartFile file) throws Exception;

    UserListDTO updateWithAvatar(UserAddDTO userAddDTO);
    
    /**
     * 获取用户的角色ID列表
     * @param userId 用户ID
     * @return 角色ID列表
     */
    List<Long> getRoleIdsByUserId(Long userId);

    /**
     * 根据用户ID查询用户对应的角色
     * @param userId 用户ID
     * @return 角色列表
     */
    List<Roles> queryUserRoles(Integer userId);


    /**
     * 为用户分配角色
     * @param userId 用户ID
     * @param roleIds 角色ID列表
     */
    void assignRoles(Integer userId, List<Integer> roleIds);
    
    /**
     * 获取用户统计数据
     * @return 用户统计信息
     */
    com.example.demo.DTO.UserDTO.UserStatisticsDTO getUserStatistics();
}