package com.example.demo.Service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.demo.DTO.ChangePasswordDTO;
import com.example.demo.VO.LoginDeviceVO;
import com.example.demo.VO.SecurityLogVO;
import com.example.demo.Entity.SecurityLog;
import com.example.demo.Entity.Admin;
import com.example.demo.Entity.ClientInfo;
import com.example.demo.exception.BussinessException;
import com.example.demo.Mapper.SecurityLogMapper;
import com.example.demo.response.ResponseCode;
import com.example.demo.Service.AdminService;
import com.example.demo.Service.ISecurityLogService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.demo.util.ClientInfoUtil;
import com.example.demo.util.PasswordUtil;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

/**
 * <p>
 * 安全日志表 服务实现类
 * </p>
 *
 * @author author
 * @since 2026-03-05
 */
@Service
@Slf4j
public class SecurityLogServiceImpl extends ServiceImpl<SecurityLogMapper, SecurityLog> implements ISecurityLogService {

//    @Autowired
//    private SecurityLogMapper securityLogMapper;

    @Autowired
    private AdminService adminService;

    @Autowired
    private ClientInfoUtil clientInfoUtil;

    @Autowired
    private PasswordUtil passwordUtil;



    @Override
    @Transactional(rollbackFor = Exception.class)
    /**
     * 修改密码
     * **/
    public void changePassword(long adminId, ChangePasswordDTO changePasswordDTO) {


        try {
            //1.验证新密码和确认密码是否一致
            if(!changePasswordDTO.getNewPassword().equals(changePasswordDTO.getConfirmPassword())) {
                throw new BussinessException(ResponseCode.PASSWORD_NOT_MATCH);
            }

            //2.获取管理员信息(去admin实体类中获取管理员的密码,前提，验证管理员是否存在)
            Admin admin = adminService.getById(adminId);
            if(admin == null){
                throw new BussinessException(ResponseCode.ADMIN_NOT_EXIST);
            }

            //3.验证旧密码是否正确
            if (!passwordUtil.validatePassword(changePasswordDTO.getOldPassword(), admin.getUserpwd())) {
                throw new BussinessException(ResponseCode.OLD_PASSWORD_ERROR);
            }

            //当旧密码和新密码相同时，抛出异常
            if (passwordUtil.validatePassword(changePasswordDTO.getNewPassword(), admin.getUserpwd())) {
                throw new BussinessException(ResponseCode.DIFF_PASSWORD);
            }



            //4.对新密码进行加密，并保存到数据库
            admin.setUserpwd(passwordUtil.encodePassword(changePasswordDTO.getNewPassword()));
            adminService.updateById(admin);


            //获取客户端信息
            ClientInfo clientInfo = clientInfoUtil.getClientInfo();


            //5.将对应的操作保存到安全日志表中
            SecurityLog log = new SecurityLog();
            log.setAdminId(adminId);
            log.setActionType("changePassword");


            String name = admin.getName();

            log.setActionDesc("管理员"+name+"修改密码");

            log.setIpAddress(clientInfo.getIpAddress());      // 调用实例方法
            log.setDeviceInfo(clientInfo.getUserAgent());     // 设置设备信息


            log.setActionTime(LocalDateTime.now());
            log.setResult("success");
            boolean saveResult = save(log);
            if(!saveResult){
                throw new BussinessException(ResponseCode.PASSWORD_UPDATE_SUCCESS);
            }
        } catch (BussinessException e) {
            System.err.println("密码修改过程中发生错误: " + e.getMessage());
            throw e;
        }
    }

    @Override
    /**
     * 获取安全日志
     * **/
    public PageInfo<SecurityLogVO> getLoginLogs(int pageNum, int pageSize) {

        //1.通过 PageHelper 进行分页查询
        PageHelper.startPage(pageNum,pageSize);

        //2.查询安全日志，按照时间倒序排序
        // 使用 Page 对象接收查询结果，保留分页信息
        Page<SecurityLog> securityLogsPage = (Page<SecurityLog>) list(
                new LambdaQueryWrapper<SecurityLog>()
                        .ne(SecurityLog::getActionType, "login")
                        .orderByDesc(SecurityLog::getActionType)
        );

        //3.将 SecurityLog 转换为 SecurityLogVO
        List<SecurityLogVO> voList = securityLogsPage.stream().map(
                SecurityLogVO::fromEntity
        ).toList();

        //4.创建 PageInfo 并设置正确的总数
        PageInfo<SecurityLogVO> pageInfo = new PageInfo<>(voList);
        pageInfo.setTotal(securityLogsPage.getTotal());
        pageInfo.setPageNum(securityLogsPage.getPageNum());
        pageInfo.setPageSize(securityLogsPage.getPageSize());
        pageInfo.setPages(securityLogsPage.getPages());
//        pageInfo.setHasNextPage(securityLogsPage.isHasNextPage());
//        pageInfo.setHasPreviousPage(securityLogsPage.isHasPreviousPage());
        return pageInfo;
    }


    /**
     * 获取所有登录设备
     * **/
    @Override
    public PageInfo<LoginDeviceVO> getAllLoginDevices(int pageNum, int pageSize) {
        // 检查当前用户是否为管理员（这里可以根据实际权限系统调整）
        // long adminId = StpUtil.getLoginIdAsLong();

        // 从安全日志表中获取所有用户的登录记录（不分页，因为需要去重）
        List<SecurityLog> allLoginLogs = list(
                new LambdaQueryWrapper<SecurityLog>()
                        .eq(SecurityLog::getActionType, "login")
                        .orderByDesc(SecurityLog::getActionTime)
        );

        // 按设备信息去重，只保留每个设备的最新记录
        List<LoginDeviceVO> uniqueDeviceList = new ArrayList<>();
        Set<String> seenDevices = new HashSet<>();

        for (SecurityLog log : allLoginLogs) {

            // 创建设备标识：用户名+设备信息+IP地址
            Long adminId = log.getAdminId();

            //当adminId在users表中查不到对应的用户信息时，说明该用户已被删除，删除该条记录
            if(adminService.getById(adminId) == null){
                //删除该条记录
                removeById(log.getId());
                continue;
            }

            String username = adminService.getById(adminId).getUsername();


//            String deviceIdentifier = username + "|" + log.getDeviceInfo() + "|" + log.getIpAddress();

            if (!seenDevices.contains(adminId.toString())) {
                seenDevices.add(adminId.toString());

                LoginDeviceVO device = LoginDeviceVO.fromEntity(log, username);
                device.setDevice(log.getDeviceInfo());
                device.setIpAddress(log.getIpAddress());

                device.setLoginTime(log.getActionTime());

                // 根据Sa-Token的会话管理判断设备是否在线
                // 实际上是判断该用户是否还在该设备上保持登录状态
                List<String> tokenValueList = StpUtil.getTokenValueListByLoginId(log.getAdminId());
                // 检查指定用户是否还处于登录状态
                // 在Sa-Token中，检查特定账号是否在线的正确方法
                // 通过检查指定账号的所有token是否有效


                if (!tokenValueList.isEmpty()) {// 如果有有效的token，则用户在线
                    device.setStatus("在线");
                } else {
                    device.setStatus("离线");
                }

                uniqueDeviceList.add(device);
            }
        }

        // 现在对去重后的列表进行分页
        int total = uniqueDeviceList.size();
        int startIndex = (pageNum - 1) * pageSize;
        int endIndex = Math.min(startIndex + pageSize, total);

        List<LoginDeviceVO> pagedDevices = uniqueDeviceList.subList(startIndex, endIndex);
        PageInfo<LoginDeviceVO> result = new PageInfo<>(pagedDevices);
        result.setTotal(total);
        return result;
    }

    @Override
    public void forceLogout(Map<String, String> params) {
        // 实现强制下线逻辑
        // 这里可以根据设备信息强制下线特定会话
        String deviceInfo = params.get("deviceInfo");
        String ipAddress = params.get("ipAddress");
        String token = params.get("token"); // 也接受token参数以兼容不同场景

        // 实际应用中，这里应该调用Sa-Token的会话管理功能
        // 来强制下线特定的用户会话
        if (token != null && !token.isEmpty()) {
            // 如果提供了token，则根据token下线
            StpUtil.logoutByTokenValue(token);
        } else {
            // 如果没有提供有效的token，目前无法执行强制下线
            // 在完整实现中，需要建立设备信息和token之间的映射关系
            log.warn("没有提供有效的token，无法执行强制下线操作: " + deviceInfo);
            throw new BussinessException(ResponseCode.FORCE_LOGOUT_ERROR);

        }

        log.info("成功强制下线设备: " + deviceInfo + ", IP: " + ipAddress + ", Token: " + token);


    }

}


