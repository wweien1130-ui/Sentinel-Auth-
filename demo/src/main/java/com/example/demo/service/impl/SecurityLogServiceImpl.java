package com.example.demo.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.demo.DTO.ChangePasswordDTO;
import com.example.demo.VO.LoginDeviceVO;
import com.example.demo.VO.SecurityLogVO;
import com.example.demo.entity.SecurityLog;
import com.example.demo.entity.Admin;
import com.example.demo.entity.ClientInfo;
import com.example.demo.exception.BussinessException;
import com.example.demo.mapper.SecurityLogMapper;
import com.example.demo.service.AdminService;
import com.example.demo.service.ISecurityLogService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.demo.util.ClientInfoUtil;
import com.example.demo.util.PasswordUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * <p>
 * 安全日志表 服务实现类
 * </p>
 *
 * @author author
 * @since 2026-03-05
 */
@Service
public class SecurityLogServiceImpl extends ServiceImpl<SecurityLogMapper, SecurityLog> implements ISecurityLogService {

    @Autowired
    private SecurityLogMapper securityLogMapper;

    @Autowired
    private AdminService adminService;

    @Autowired
    private ClientInfoUtil clientInfoUtil;

    @Autowired
    private PasswordUtil passwordUtil;



    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changePassword(long adminId, ChangePasswordDTO changePasswordDTO) {


        try {
            //1.验证新密码和确认密码是否一致
            if(!changePasswordDTO.getNewPassword().equals(changePasswordDTO.getConfirmPassword())) {
                throw new BussinessException("新密码和确认密码不一致");
            }

            //2.获取管理员信息(去admin实体类中获取管理员的密码,前提，验证管理员是否存在)
            Admin admin = adminService.getById(adminId);
            if(admin == null){
                throw new BussinessException("管理员不存在");
            }

            //3.验证旧密码是否正确
            if (!passwordUtil.validatePassword(changePasswordDTO.getOldPassword(), admin.getUserpwd())) {
                throw new BussinessException("旧密码错误");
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
            log.setLocation(clientInfo.getLocation());        // 设置地理位置

            log.setActionTime(LocalDateTime.now());
            log.setResult("success");
            boolean saveResult = save(log);
            if(!saveResult){
                throw new BussinessException("修改密码成功,但保存日志失败");
            }
        } catch (BussinessException e) {
            System.err.println("密码修改过程中发生错误: " + e.getMessage());
            throw e;
        }
    }

    @Override
    public PageInfo<SecurityLogVO> getLoginLogs(int pageNum, int pageSize) {

        //使用PageHelper进行分页查询
        PageHelper.startPage(pageNum, pageSize);

        //查询安全日志，按照时间倒序查询
        List<SecurityLog> securityLogs = list(
              new  LambdaQueryWrapper <SecurityLog>()
                      .orderByDesc(SecurityLog::getActionTime)
        );

        //将查询到的安全日志转换为VO对象

        // 转换为VO列表
        List<SecurityLogVO> voList = securityLogs.stream()
                .map(SecurityLogVO::fromEntity)
                .toList();

        //创建新的PageInfo包装VO列表
        PageInfo<SecurityLogVO> pageinfo = new PageInfo<>(voList);
        pageinfo.setTotal(securityLogs.size());
        return pageinfo;


    }

    // 该方法现在在Controller中直接实现，返回安全设置信息
    // 此处保留方法以满足接口要求，但可以为空实现或删除
}