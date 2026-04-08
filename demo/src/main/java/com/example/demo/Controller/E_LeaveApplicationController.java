package com.example.demo.Controller;

import cn.dev33.satoken.stp.StpUtil;
import com.example.demo.Entity.LeaveApplication;
import com.example.demo.Service.ILeaveApplicationService;
import com.example.demo.response.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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

    @Operation(summary = "提交请假申请", description = "员工提交请假申请")
    @PostMapping("/submit")
    public R<LeaveApplication> submitLeaveApplication(@RequestBody LeaveApplication leaveApplication) {
        Long userId = Long.parseLong(StpUtil.getLoginIdAsString());
        leaveApplication.setUserId(userId);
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

    @Operation(summary = "获取待审批列表", description = "获取用户需要审批的请假申请列表")
    @GetMapping("/approval-list")
    public R<List<LeaveApplication>> getApprovalLeaveCount() {
        Long userId = Long.parseLong(StpUtil.getLoginIdAsString());
        List<LeaveApplication> applications = leaveApplicationService.getApprovalApplications(userId);
        return R.data(applications);
    }

    /*@Operation(summary = "审批请假申请", description = "审批员工的请假申请")
    @PostMapping("/approve")
    public R<LeaveApplication> approveApplication(@RequestParam Long applicationId, @RequestParam String status, @RequestParam(required = false) String opinion) {
        Long userId = Long.parseLong(StpUtil.getLoginIdAsString());
        LeaveApplication application = leaveApplicationService.approveApplication(applicationId, userId, status, opinion);
        return R.data(application);
    }*/

}
