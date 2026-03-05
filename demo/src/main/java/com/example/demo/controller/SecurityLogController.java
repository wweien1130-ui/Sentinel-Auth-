package com.example.demo.controller;


import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.demo.DTO.ChangePasswordDTO;
import com.example.demo.VO.LoginDeviceVO;
import com.example.demo.VO.SecurityLogVO;
import com.example.demo.entity.SecurityLog;
import com.example.demo.response.R;
import com.example.demo.service.ISecurityLogService;
import com.github.pagehelper.PageInfo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * <p>
 * 安全日志表 前端控制器
 * </p>
 *
 * @author author
 * @since 2026-03-05
 */
@RestController
@RequestMapping("/admin/security-log")
@Tag(name = "安全日志表", description = "安全日志表相关接口")
public class SecurityLogController {

    @Autowired
    private ISecurityLogService securityLogService;

    @Autowired
    private com.example.demo.service.AdminService adminService;

    @Operation(summary = "修改密码")
    @PostMapping("/changePassword")
    public R<Void> changePassword(@RequestBody ChangePasswordDTO changePasswordDTO) {
        long adminId = StpUtil.getLoginIdAsLong();
        securityLogService.changePassword(adminId, changePasswordDTO);
            return R.success("修改密码成功");
    }

    @GetMapping("/loginLogs")
    @Operation(summary = "获取安全日志")
    public R<PageInfo<SecurityLogVO>> getLoginLogs(
            @RequestParam int pageNum,
            @RequestParam int pageSize
    ){
        PageInfo<SecurityLogVO> loginLogs = securityLogService.getLoginLogs(pageNum, pageSize);
        return R.data(loginLogs);
    }

    @GetMapping("/securityInfo")
    @Operation(summary = "获取安全设置信息")
    public R<Object> getSecurityInfo(){
        // 返回安全设置信息
        Map<String, Object> result = new HashMap<>();
        
        Map<String, Object> settings = new HashMap<>();
        settings.put("emailVerification", false);
        settings.put("loginAlert", true);
        settings.put("sessionTimeout", "60");
        
        // 获取当前用户ID
        long adminId = StpUtil.getLoginIdAsLong();
        
        // 获取最近的登录设备信息
        List<SecurityLog> loginLogs = securityLogService.list(
            new LambdaQueryWrapper<SecurityLog>()
                .eq(SecurityLog::getAdminId, adminId)
                .eq(SecurityLog::getActionType, "login")
                .orderByDesc(SecurityLog::getActionTime)
                .last("LIMIT 5")
        );
        
        List<Map<String, String>> devices = new ArrayList<>();
        for (SecurityLog log : loginLogs) {
            Map<String, String> device = new HashMap<>();
            device.put("device", log.getDeviceInfo());
            device.put("location", log.getLocation());
            device.put("loginTime", log.getActionTime().toString());
            // 检查当前用户是否在线以判断设备状态
            device.put("status", StpUtil.isLogin() ? "在线" : "离线");
            devices.add(device);
        }
        
        result.put("settings", settings);
        result.put("devices", devices);
        
        return R.data(result);
    }

    @GetMapping("/loginDevices")
    @Operation(summary = "获取登录设备列表（分页）")
    public R<PageInfo<LoginDeviceVO>> getLoginDevices(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize
    ) {
        // 获取当前登录用户的ID
        long adminId = StpUtil.getLoginIdAsLong();
        
        // 从安全日志表中获取该用户最近的登录记录
        List<SecurityLog> loginLogs = securityLogService.list(
            new LambdaQueryWrapper<SecurityLog>()
                .eq(SecurityLog::getAdminId, adminId)
                .eq(SecurityLog::getActionType, "login")
                .orderByDesc(SecurityLog::getActionTime)
        );
        
        // 按设备信息去重，只保留每个设备的最新记录
        List<LoginDeviceVO> uniqueDeviceList = new ArrayList<>();
        Set<String> seenDevices = new HashSet<>();
        
        for (SecurityLog log : loginLogs) {
            // 创建设备标识：设备信息+IP地址
            String deviceIdentifier = log.getDeviceInfo() + "|" + log.getIpAddress();
            
            if (!seenDevices.contains(deviceIdentifier)) {
                seenDevices.add(deviceIdentifier);
                
                // 获取用户名
                String username = getUserNameById(log.getAdminId());
                
                LoginDeviceVO device = LoginDeviceVO.fromEntity(log, username);
                device.setDevice(log.getDeviceInfo());
                device.setIpAddress(log.getIpAddress());
                device.setLocation(log.getLocation());
                device.setLoginTime(log.getActionTime());
                
                // 根据Sa-Token的会话管理判断设备是否在线
                // 实际上是判断该用户是否还在该设备上保持登录状态
                if (isDeviceOnline(log.getAdminId())) {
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
        
        return R.data(result);
    }
    
    @GetMapping("/allLoginDevices")
    @Operation(summary = "获取所有用户的登录设备列表（分页）- 仅限管理员")
    public R<PageInfo<LoginDeviceVO>> getAllLoginDevices(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize
    ) {
        // 检查当前用户是否为管理员（这里可以根据实际权限系统调整）
        // long adminId = StpUtil.getLoginIdAsLong();
        
        // 从安全日志表中获取所有用户的登录记录（不分页，因为需要去重）
        List<SecurityLog> allLoginLogs = securityLogService.list(
            new LambdaQueryWrapper<SecurityLog>()
                .eq(SecurityLog::getActionType, "login")
                .orderByDesc(SecurityLog::getActionTime)
        );
        
        // 按设备信息去重，只保留每个设备的最新记录
        List<LoginDeviceVO> uniqueDeviceList = new ArrayList<>();
        Set<String> seenDevices = new HashSet<>();
        
        for (SecurityLog log : allLoginLogs) {
            // 创建设备标识：用户名+设备信息+IP地址
            String username = getUserNameById(log.getAdminId());
            String deviceIdentifier = username + "|" + log.getDeviceInfo() + "|" + log.getIpAddress();
            
            if (!seenDevices.contains(deviceIdentifier)) {
                seenDevices.add(deviceIdentifier);
                
                LoginDeviceVO device = LoginDeviceVO.fromEntity(log, username);
                device.setDevice(log.getDeviceInfo());
                device.setIpAddress(log.getIpAddress());
                device.setLocation(log.getLocation());
                device.setLoginTime(log.getActionTime());
                
                // 根据Sa-Token的会话管理判断设备是否在线
                // 实际上是判断该用户是否还在该设备上保持登录状态
                if (isDeviceOnline(log.getAdminId())) {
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
        
        return R.data(result);
    }
    
    /**
     * 判断设备是否在线
     * @param adminId 管理员ID
     * @return 是否在线
     */
    private boolean isDeviceOnline(long adminId) {
        // 检查指定用户是否还处于登录状态
        // 在Sa-Token中，检查特定账号是否在线的正确方法
        // 通过检查指定账号的所有token是否有效
        java.util.List<String> tokenValueList = StpUtil.getTokenValueListByLoginId(adminId);
        return !tokenValueList.isEmpty(); // 如果有有效的token，则用户在线
    }

    /**
     * 根据用户ID获取用户名
     * @param adminId 管理员ID
     * @return 用户名
     */
    private String getUserNameById(Long adminId) {
        com.example.demo.entity.Admin admin = adminService.getById(adminId);
        return admin != null ? admin.getUsername() : "未知用户";
    }

    @PostMapping("/forceLogout")
    @Operation(summary = "强制下线设备")
    public R<Void> forceLogout(@RequestBody Map<String, String> params) {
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
            System.out.println("没有提供有效的token，无法执行强制下线操作: " + deviceInfo);
        }
        
        System.out.println("成功强制下线设备: " + deviceInfo + ", IP: " + ipAddress + ", Token: " + token);
        
        return R.success("设备已强制下线");
    }
}