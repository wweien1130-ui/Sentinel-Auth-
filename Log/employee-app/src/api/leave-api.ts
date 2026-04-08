import request from './request'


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
 * @returns 用户请假记录
 */
export const  getUserLeaveApplications = () => {
  return request({
    url: '/employee/leave/my-applications',
    method: 'get'
  })
}
