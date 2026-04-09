package com.example.demo.Service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.demo.Entity.LeaveApplication;

import java.util.List;

/**
 * <p>
 * 请假申请服务接口
 * </p>
 *
 * @author author
 * @since 2026-04-05
 */
public interface ILeaveApplicationService extends IService<LeaveApplication> {

    /**
     * 提交请假申请
     * @param leaveApplication 请假申请信息
     * @return 提交结果
     */
    LeaveApplication submitApplication(LeaveApplication leaveApplication);

    /**
     * 审批请假申请
     * @param applicationId 申请ID
     * @param approverId 审批人ID
     * @param status 审批状态：已批准/已拒绝
     * @param opinion 审批意见
     * @return 审批结果
     */
    LeaveApplication approveApplication(Long applicationId, Long approverId, String status, String opinion);

    /**
     * 获取用户的请假申请列表
     * @param userId 用户ID
     * @param status 状态（可选）
     * @return 请假申请列表
     */
    List<LeaveApplication> getUserApplications(Long userId, String status);

    /**
     * 获取用户需要审批的请假申请列表
     * @param userId 审批人ID
     * @return 待审批列表
     */
    List<LeaveApplication> getApprovalApplications(Long userId);

    /**
     * 获取部门员工的请假申请列表（用于部门负责人审批）
     * @param departmentId 部门ID
     * @param status 状态（可选）
     * @return 请假申请列表
     */
    List<LeaveApplication> getDepartmentLeaveApplications(Long departmentId, String status);

    Integer getLeaveCount();

}