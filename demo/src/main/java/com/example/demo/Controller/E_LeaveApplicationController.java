package com.example.demo.Controller;

import cn.dev33.satoken.stp.StpUtil;
import com.example.demo.Entity.LeaveApplication;
import com.example.demo.Entity.Users;
import com.example.demo.Service.ILeaveApplicationService;
import com.example.demo.Service.IUsersService;
import com.example.demo.response.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 请假申请控制器
 * </p>
 *
 * @author author
 * @since 2026-04-05
 */
@Tag(name = "员工端-请假管理", description = "请假申请相关接口")
@RestController
@RequestMapping("/employee/leave")
public class E_LeaveApplicationController {

    @Autowired
    private ILeaveApplicationService leaveApplicationService;

    @Autowired
    private IUsersService usersService;

    @Operation(summary = "获取当前用户信息", description = "获取当前登录用户的基本信息，包括是否为部门负责人")
    @GetMapping("/current-user")
    public R<Map<String, Object>> getCurrentUserInfo() {
        Long userId = Long.parseLong(StpUtil.getLoginIdAsString());
        Users user = usersService.getById(userId);

        Map<String, Object> result = new HashMap<>();
        if (user != null) {
            result.put("id", user.getId());
            result.put("username", user.getUsername());
            result.put("name", user.getName());
            result.put("isAdmin", user.getIsAdmin());
            result.put("departmentId", user.getDepartmentId());
        }
        return R.data(result);
    }

    @Operation(summary = "提交请假申请", description = "员工提交请假申请")
    @PostMapping("/submit")
    public R<LeaveApplication> submitLeaveApplication(@RequestBody LeaveApplication leaveApplication) {
        Long userId = Long.parseLong(StpUtil.getLoginIdAsString());
        Users user = usersService.getById(userId);
        leaveApplication.setUserId(userId);
        if (user != null) {
            leaveApplication.setUserName(user.getName());
            if (user.getDepartmentId() != null) {
                leaveApplication.setDepartmentId(user.getDepartmentId());
            }
        }
        LeaveApplication application = leaveApplicationService.submitApplication(leaveApplication);
        return R.data(application);
    }

    @Operation(summary = "获取我的请假列表", description = "获取用户的请假申请列表")
    @GetMapping("/my-applications")
    public R<List<LeaveApplication>> getUserLeaveApplications(@RequestParam(required = false) String status) {
        Long userId = Long.parseLong(StpUtil.getLoginIdAsString());
        List<LeaveApplication> applications = leaveApplicationService.getUserApplications(userId, status);
        return R.data(applications);
    }

    @Operation(summary = "获取部门员工的请假申请列表", description = "获取部门负责人在部门内的所有员工请假记录")
    @GetMapping("/department-applications")
    public R<List<LeaveApplication>> getDepartmentLeaveApplications(@RequestParam(required = false) String status) {
        Long userId = Long.parseLong(StpUtil.getLoginIdAsString());
        Users user = usersService.getById(userId);
        
        if (user == null || user.getIsAdmin() == null || user.getIsAdmin() != 1) {
            return R.fail("无权限访问");
        }
        
        if (user.getDepartmentId() == null) {
            return R.fail("该用户未分配部门");
        }
        
        List<LeaveApplication> applications = leaveApplicationService.getDepartmentLeaveApplications(user.getDepartmentId(), status);
        return R.data(applications);
    }

    @Operation(summary = "获取待审批请假数量", description = "获取当前用户部门需要审批的请假数量")
    @GetMapping("/pending-count")
    public R<Integer> getPendingLeaveCount() {
        Long userId = Long.parseLong(StpUtil.getLoginIdAsString());
        Users user = usersService.getById(userId);
        
        if (user == null || user.getIsAdmin() == null || user.getIsAdmin() != 1) {
            return R.data(0);
        }
        
        if (user.getDepartmentId() == null) {
            return R.data(0);
        }
        
        List<LeaveApplication> applications = leaveApplicationService.getDepartmentLeaveApplications(user.getDepartmentId(), "待审批");
        return R.data(applications.size());
    }

    @Operation(summary = "审批请假申请", description = "审批员工的请假申请")
    @PostMapping("/approve")
    public R<LeaveApplication> approveApplication(@RequestBody Map<String, Object> params) {
        Long applicationId = Long.parseLong(params.get("applicationId").toString());
        String status = params.get("status").toString();
        String opinion = params.get("opinion") != null ? params.get("opinion").toString() : null;
        
        Long userId = Long.parseLong(StpUtil.getLoginIdAsString());
        LeaveApplication application = leaveApplicationService.approveApplication(applicationId, userId, status, opinion);
        return R.data(application);
    }

}