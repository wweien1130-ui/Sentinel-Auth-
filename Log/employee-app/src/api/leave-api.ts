import request from './request'

/**
 * 获取当前用户信息（包含是否为部门负责人）
 * @returns 用户信息
 */
export const getCurrentUser = () => {
  return request({
    url: '/employee/leave/current-user',
    method: 'get'
  })
}

/**
 * 提交请假申请
 * @param data 请假申请数据
 * @returns 请假申请结果
 */
export const submitLeaveApplication = (data: any) => {
  return request({
    url: '/employee/leave/submit',
    method: 'post',
    data
  })
}

/**
 * 获取用户请假记录
 * @param status 状态筛选（可选）
 * @returns 用户请假记录
 */
export const getUserLeaveApplications = (status?: string) => {
  return request({
    url: '/employee/leave/my-applications',
    method: 'get',
    params: { status }
  })
}

/**
 * 获取部门员工的请假申请列表（部门负责人使用）
 * @param status 状态筛选（可选）
 * @returns 部门请假申请列表
 */
export const getDepartmentLeaveApplications = (status?: string) => {
  return request({
    url: '/employee/leave/department-applications',
    method: 'get',
    params: { status }
  })
}

/**
 * 审批请假申请
 * @param applicationId 申请ID
 * @param status 审批状态：已批准/已拒绝
 * @param opinion 审批意见（可选）
 * @returns 审批结果
 */
export const approveLeaveApplication = (applicationId: number, status: string, opinion?: string) => {
  return request({
    url: '/employee/leave/approve',
    method: 'post',
    data: {
      applicationId,
      status,
      opinion
    }
  })
}