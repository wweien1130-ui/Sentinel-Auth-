package com.example.demo.Controller;


import cn.dev33.satoken.stp.StpUtil;
import com.example.demo.DTO.ChangePasswordDTO;
import com.example.demo.VO.LoginDeviceVO;
import com.example.demo.VO.SecurityLogVO;
import com.example.demo.annotation.SystemLog;
import com.example.demo.annotation.SystemLogType;
import com.example.demo.response.R;
import com.example.demo.Service.ISecurityLogService;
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

//    @Autowired
//    private com.example.demo.service.AdminService adminService;


    /**
     * 修改密码
     * **/
    @Operation(summary = "修改密码")
    @PostMapping("/changePassword")
    @SystemLog(value = "修改密码", logType = SystemLogType.PASSWORD_CHANGE)
    public R<Void> changePassword(@RequestBody ChangePasswordDTO changePasswordDTO) {
        long adminId = StpUtil.getLoginIdAsLong();
        securityLogService.changePassword(adminId, changePasswordDTO);
            return R.success("修改密码成功");
    }

    /**
     * 获取登录记录
     * **/
    @GetMapping("/loginLogs")
    @Operation(summary = "获取安全日志")
    public R<PageInfo<SecurityLogVO>> getLoginLogs(@RequestParam int pageNum, @RequestParam int pageSize){
        PageInfo<SecurityLogVO> loginLogs = securityLogService.getLoginLogs(pageNum, pageSize);
        return R.data(loginLogs);
    }


    /**
     * 获取所有用户的登录设备列表（分页）- 仅限管理员
     * **/
    @GetMapping("/allLoginDevices")
    @Operation(summary = "获取所有用户的登录设备列表（分页）- 仅限管理员")
    public R<PageInfo<LoginDeviceVO>> getAllLoginDevices(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        PageInfo<LoginDeviceVO> result = securityLogService.getAllLoginDevices(pageNum, pageSize);
        
        return R.data(result);
    }
    


    @PostMapping("/forceLogout")
    @Operation(summary = "强制下线设备")
    @SystemLog(value = "强制下线设备", logType = SystemLogType.SECURITY_SETTINGS)
    public R<Void> forceLogout(@RequestBody Map<String, String> params) {

        securityLogService.forceLogout(params);
        return R.success("设备已强制下线");
    }
}