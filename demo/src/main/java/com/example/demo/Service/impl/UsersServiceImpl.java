package com.example.demo.Service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.demo.DTO.UserDTO.UserAddDTO;
import com.example.demo.DTO.UserDTO.UserListDTO;
import com.example.demo.Entity.Roles;
import com.example.demo.Entity.Users;
import com.example.demo.Mapper.UsersMapper;
import com.example.demo.Service.IUserRolesService;
import com.example.demo.Service.IUsersService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.demo.util.AliyunOSSOperator;
import com.example.demo.util.PasswordUtil;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * <p>
 * 用户表 服务实现类
 * </p>
 *
 * @author author
 * @since 2026-03-10
 */
@Service
public class UsersServiceImpl extends ServiceImpl<UsersMapper, Users> implements IUsersService {

    @Autowired
    private UsersMapper usersMapper;

    @Autowired
    private PasswordUtil passwordUtil;

    @Autowired
    private IUserRolesService userRolesService;

    @Autowired
    private AliyunOSSOperator aliyunOSSOperator;



    private boolean isValidCondition(String key,String value){
        return key != null && !key.trim().isEmpty()
                && value != null && !value.trim().isEmpty();
    }

    @Override
    public PageInfo<UserListDTO> queryPageList(Map<String, Object> params, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum,pageSize);

        LambdaQueryWrapper<Users> queryWrapper
                =new LambdaQueryWrapper<>();

        params.forEach((key,value)->{
            if(isValidCondition(key,value.toString())){
                if(key.equals("username")){
                    queryWrapper.like(Users::getUsername,value);
                }

                if(key.equals("name")){
                    queryWrapper.like(Users::getName,value);
                }

                if(key.equals("tel")){
                    queryWrapper.like(Users::getTel,value);
                }
            }

            if(isValidCondition(key,value.toString())){
                if(key.equals("startTime")){
                    queryWrapper.ge(Users::getCreatedAt, value);
                }

                if(key.equals("endTime")){
                    queryWrapper.le(Users::getCreatedAt, value);
                }
            }
        });

        queryWrapper.orderByDesc(Users::getCreatedAt);
        Page<Users> usersList = (Page<Users>)usersMapper.selectList(queryWrapper);
        List<UserListDTO> list = usersList.stream().map(
                UserListDTO::fromEntity
        ).toList();

        // 查询每个用户的角色信息
        for (UserListDTO userDTO : list) {
            List<String> roles = userRolesService.getUserRoles(userDTO.getId());
            userDTO.setRoles(roles);
        }


        PageInfo<UserListDTO> pageInfo = new PageInfo<>(list);
        pageInfo.setTotal(usersList.getTotal());
        pageInfo.setPageNum(usersList.getPageNum());
        pageInfo.setPageSize(usersList.getPageSize());
        pageInfo.setPages(usersList.getPages());
//        pageInfo.setHasNextPage(usersList.isHasNextPage());
//        pageInfo.setHasPreviousPage(usersList.isHasPreviousPage());

        return pageInfo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addWithAvatar(UserAddDTO ud) {

        Users users = new Users();

        if(ud.getName() != null &&  !ud.getName().trim().isEmpty()){
            users.setName(ud.getName());
        }

        if(ud.getTel() != null &&  !ud.getTel().trim().isEmpty()){
            users.setTel(ud.getTel());
        }
        if(ud.getUsername() != null &&  !ud.getUsername().trim().isEmpty()){
        users.setUsername(ud.getUsername());
        }

        // 密码验证和设置 - 密码是必需的
        String pwd = ud.getUserpwd();
//        String confirmPwd = ud.getConfirmPassword();

        if(pwd == null || pwd.trim().isEmpty()) {
            throw new IllegalArgumentException("密码不能为空");
        }

//        if(confirmPwd == null || !pwd.trim().equals(confirmPwd.trim())) {
//            throw new IllegalArgumentException("密码和确认密码不匹配");
//        }

        // 密码加密
        String encryptedPassword = passwordUtil.encodePassword(pwd.trim());
        users.setUserpwd(encryptedPassword);

        if(ud.getSex() != null &&  !ud.getSex().trim().isEmpty()){
            users.setSex(ud.getSex());
        }


        // 设置头像URL
        if(ud.getHeadurl() != null) {
            users.setHeadurl(ud.getHeadurl());
        }



        usersMapper.insert(users);
    }

    @Override
    public String uploadAvatar(MultipartFile file) throws Exception {
        //上传头像到OSS
        return aliyunOSSOperator.upload(file.getBytes(), Objects.requireNonNull(file.getOriginalFilename()));
    }

    @Override
    public UserListDTO updateWithAvatar(UserAddDTO ud) {
        String username = ud.getUsername();


//        LambdaQueryWrapper<Users> queryWrapper = new LambdaQueryWrapper<>();
//        queryWrapper.eq(Users::getUsername,username);

        // Users users = usersMapper.selectOne(queryWrapper);

        Users users = null;
        if (ud.getId() != null) {
            users = usersMapper.selectById(ud.getId());
        } else if (ud.getUsername() != null) {
            LambdaQueryWrapper<Users> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(Users::getUsername, ud.getUsername());
            users = usersMapper.selectOne(queryWrapper);
        }
        if (users == null) {
            throw new IllegalArgumentException("用户不存在，无法更新");
        }

        if(ud.getName() != null &&  !ud.getName().trim().isEmpty()){
            if (!users.getName().equals(ud.getName())) {
                users.setName(ud.getName());
            }
        }

        if(ud.getTel() != null &&  !ud.getTel().trim().isEmpty()){
            if (!users.getTel().equals(ud.getTel())) {
                users.setTel(ud.getTel());
            }
        }

        if(ud.getSex() != null &&  !ud.getSex().trim().isEmpty()){
            if (!users.getSex().equals(ud.getSex())) {
                users.setSex(ud.getSex());
            }
        }

        if(ud.getHeadurl() != null &&  !ud.getHeadurl().trim().isEmpty()) {
            if (!users.getHeadurl().equals(ud.getHeadurl())) {
                users.setHeadurl(ud.getHeadurl());
            }
        }

        usersMapper.updateById(users);
        return UserListDTO.fromEntity(users);
    }

    @Override
    public List<Long> getRoleIdsByUserId(Long userId) {
        return userRolesService.getRoleIdsByUserId(userId);
    }

    @Override
    public List<Roles> queryUserRoles(Integer userId) {

        return userRolesService.queryUserRoles(userId);
    }

    @Override
    public void assignRoles(Integer userId, List<Integer> roleIds) {
        userRolesService.assignRolesToUser(Long.valueOf(userId), roleIds.stream().map(Integer::longValue).toList());


    }
}