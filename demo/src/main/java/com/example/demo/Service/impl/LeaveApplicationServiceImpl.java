package com.example.demo.Service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.demo.Entity.LeaveApplication;
import com.example.demo.Mapper.LeaveApplicationMapper;
import com.example.demo.Service.ILeaveApplicationService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * <p>
 * 请假申请服务实现
 * </p>
 *
 * @author author
 * @since 2026-04-05
 */
@Service
public class LeaveApplicationServiceImpl extends ServiceImpl<LeaveApplicationMapper, LeaveApplication> implements ILeaveApplicationService {

    @Override
    public LeaveApplication submitApplication(LeaveApplication leaveApplication) {
        leaveApplication.setStatus("待审批");
        leaveApplication.setCreatedAt(LocalDateTime.now());
        leaveApplication.setUpdatedAt(LocalDateTime.now());
        save(leaveApplication);
        return leaveApplication;
    }

    @Override
    public LeaveApplication approveApplication(Long applicationId, Long approverId, String status, String opinion) {
        LeaveApplication application = getById(applicationId);
        if (application == null) {
            return null;
        }

        application.setStatus(status);
        application.setApproverId(approverId);
        application.setApprovalTime(LocalDateTime.now());
        application.setApprovalOpinion(opinion);
        application.setUpdatedAt(LocalDateTime.now());

        updateById(application);
        return application;
    }

    @Override
    public List<LeaveApplication> getUserApplications(Long userId, String status) {
        LambdaQueryWrapper<LeaveApplication> queryWrapper = new LambdaQueryWrapper<LeaveApplication>()
                .eq(LeaveApplication::getUserId, userId)
                .orderByDesc(LeaveApplication::getCreatedAt);

        if (status != null && !status.isEmpty()) {
            queryWrapper.eq(LeaveApplication::getStatus, status);
        }

        return list(queryWrapper);
    }

    @Override
    public List<LeaveApplication> getApprovalApplications(Long userId) {
        // 这里简化处理，实际应该根据审批人权限获取需要审批的申请
        // 例如：审批人是部门负责人，需要审批部门内员工的请假申请
        return list(new LambdaQueryWrapper<LeaveApplication>()
                .eq(LeaveApplication::getUserId, userId)
                .eq(LeaveApplication::getStatus, "待审批")
                .orderByDesc(LeaveApplication::getCreatedAt));
    }

    @Override
    public List<LeaveApplication> getDepartmentLeaveApplications(Long departmentId, String status) {
        LambdaQueryWrapper<LeaveApplication> queryWrapper = new LambdaQueryWrapper<LeaveApplication>()
                .eq(LeaveApplication::getDepartmentId, departmentId)
                .orderByDesc(LeaveApplication::getCreatedAt);

        if (status != null && !status.isEmpty()) {
            queryWrapper.eq(LeaveApplication::getStatus, status);
        }

        return list(queryWrapper);
    }

    @Override
    public Integer getLeaveCount() {
        LambdaQueryWrapper<LeaveApplication> queryWrapper = new LambdaQueryWrapper<LeaveApplication>()
                .eq(LeaveApplication::getStatus, "待审批");

        List<LeaveApplication> list = list(queryWrapper);
        return list.size();
    }

}