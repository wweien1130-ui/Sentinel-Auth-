package com.example.demo.Service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.demo.DTO.OrganizeDTO.DepartmentDTO;
import com.example.demo.DTO.UserDTO.UserAddDTO;
import com.example.demo.DTO.UserDTO.UserListDTO;
import com.example.demo.DTO.UserDTO.UserStatisticsDTO;
import com.example.demo.Entity.Roles;
import com.example.demo.Entity.Users;
import com.example.demo.Entity.Departments;
import com.example.demo.Entity.Positions;
import com.example.demo.Mapper.UsersMapper;
import com.example.demo.Service.IUserRolesService;
import com.example.demo.Service.IUsersService;
import com.example.demo.Service.IRolesService;
import com.example.demo.Service.IDepartmentsService;
import com.example.demo.Service.IPositionsService;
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

    @Autowired
    private IRolesService rolesService;

    @Autowired
    private IDepartmentsService departmentsService;

    @Autowired
    private IPositionsService positionsService;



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

        for (UserListDTO userDTO : list) {
            if (userDTO.getDepartmentId() != null) {
                DepartmentDTO departmentDTO = departmentsService.getById(userDTO.getDepartmentId());
                if (departmentDTO != null) {
                    userDTO.setDepartmentName(departmentDTO.getName());
                }
            }
            if (userDTO.getPositionId() != null) {
                Positions pos = positionsService.getById(userDTO.getPositionId());
                if (pos != null) {
                    userDTO.setPositionName(pos.getName());
                }
            }
        }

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

    @Override
    public UserStatisticsDTO getUserStatistics() {
        UserStatisticsDTO statisticsDTO = new UserStatisticsDTO();
        
        // 计算总用户数
        long totalUsers = count();
        statisticsDTO.setTotalUsers(totalUsers);
        
        // 计算活跃用户数（这里假设最近30天有登录的用户为活跃用户）
        // 注意：实际项目中需要根据具体的活跃定义来实现
        LambdaQueryWrapper<Users> activeQuery = new LambdaQueryWrapper<>();
        // 这里暂时使用总用户数作为活跃用户数，实际项目中需要根据登录记录计算
        statisticsDTO.setActiveUsers(totalUsers);
        
        // 计算角色数量
        long roleCount = rolesService.count();
        statisticsDTO.setRoleCount(roleCount);
        
        // 计算部门数量
        long departmentCount = departmentsService.count();
        statisticsDTO.setDepartmentCount(departmentCount);
        
        // 计算职位数量
        long positionCount = positionsService.count();
        statisticsDTO.setPositionCount(positionCount);
        
        // 计算今日新增用户数
        LambdaQueryWrapper<Users> todayQuery = new LambdaQueryWrapper<>();
        String today = java.time.LocalDate.now().toString();
        todayQuery.ge(Users::getCreatedAt, today + " 00:00:00");
        todayQuery.lt(Users::getCreatedAt, today + " 23:59:59");
        long todayNewUsers = count(todayQuery);
        statisticsDTO.setTodayNewUsers(todayNewUsers);
        
        // 计算最近7天新增用户数
        LambdaQueryWrapper<Users> sevenDaysQuery = new LambdaQueryWrapper<>();
        String sevenDaysAgo = java.time.LocalDate.now().minusDays(7).toString();
        sevenDaysQuery.ge(Users::getCreatedAt, sevenDaysAgo + " 00:00:00");
        long sevenDaysNewUsers = count(sevenDaysQuery);
        statisticsDTO.setSevenDaysNewUsers(sevenDaysNewUsers);
        
        // 计算最近30天新增用户数
        LambdaQueryWrapper<Users> thirtyDaysQuery = new LambdaQueryWrapper<>();
        String thirtyDaysAgo = java.time.LocalDate.now().minusDays(30).toString();
        thirtyDaysQuery.ge(Users::getCreatedAt, thirtyDaysAgo + " 00:00:00");
        long thirtyDaysNewUsers = count(thirtyDaysQuery);
        statisticsDTO.setThirtyDaysNewUsers(thirtyDaysNewUsers);
        
        return statisticsDTO;
    }
}